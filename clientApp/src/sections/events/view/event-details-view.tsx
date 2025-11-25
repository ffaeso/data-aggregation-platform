import type {TableHeadCellProps} from 'src/components/table';
import type {Event, MetaMetric, UnifiedMetric, GoogleAnalyticsMetric, EventMetricTableFilters,} from '../types';

import useSWR from 'swr';
import {sumBy} from 'es-toolkit';
import {useState, useCallback} from 'react';
import {varAlpha} from 'minimal-shared/utils';
import {useTabs, useSetState} from 'minimal-shared/hooks';

import Box from '@mui/material/Box';
import Tab from '@mui/material/Tab';
import Grid from '@mui/material/Grid';
import Tabs from '@mui/material/Tabs';
import Card from '@mui/material/Card';
import Table from '@mui/material/Table';
import Stack from '@mui/material/Stack';
import Divider from '@mui/material/Divider';
import {useTheme} from '@mui/material/styles';
import TableBody from '@mui/material/TableBody';
import CardHeader from '@mui/material/CardHeader';

import {paths} from 'src/routes/paths';

import {fDate, fIsAfter, fIsBetween} from 'src/utils/format-time';

import {fetcher, endpoints} from 'src/lib/axios';
import {DashboardContent} from 'src/layouts/dashboard';

import {Label} from 'src/components/label';
import {Iconify} from 'src/components/iconify';
import {Scrollbar} from 'src/components/scrollbar';
import {Chart, useChart} from 'src/components/chart';
import {CustomBreadcrumbs} from 'src/components/custom-breadcrumbs';
import {
  useTable,
  rowInPage,
  TableNoData,
  getComparator,
  TableHeadCustom,
  TablePaginationCustom,
} from 'src/components/table';

import {EventToolbar} from '../event-toolbar';
import {EventDetailsInfo} from '../event-details-info';
import {EventMetricAnalytic} from '../event-metric-analytic';
import {EventMetricTableRow} from '../event-metric-table-row';
import {EventMetricTableToolbar} from '../event-metric-table-toolbar';

// ----------------------------------------------------------------------

const TABLE_HEAD: TableHeadCellProps[] = [
  {id: 'date', label: 'Date'},
  {id: 'source', label: 'Source'},
  {id: 'name', label: 'Page/Campaign'},
  {id: 'newUsers', label: 'New Users', align: 'right'},
  {id: 'totalUsers', label: 'Total Users', align: 'right'},
  {id: 'spend', label: 'Spend', align: 'right'},
  {id: 'addToCart', label: 'Add to Cart', align: 'right'},
];

// ----------------------------------------------------------------------

type Props = {
  event: Event;
};

export function EventDetailsView({event}: Props) {
  const theme = useTheme();
  const tabs = useTabs('overview');
  const table = useTable({defaultOrderBy: 'date', defaultOrder: 'desc'});

  const {data: gaMetrics = []} = useSWR<GoogleAnalyticsMetric[]>(
    endpoints.events.gaMetrics(event.id),
    fetcher
  );

  const {data: metaMetrics = []} = useSWR<MetaMetric[]>(
    endpoints.events.metaMetrics(event.id),
    fetcher
  );

  const filters = useSetState<EventMetricTableFilters>({
    name: '',
    source: 'all',
    startDate: null,
    endDate: null,
  });
  const {state: currentFilters, setState: updateFilters} = filters;

  const dateError = fIsAfter(currentFilters.startDate, currentFilters.endDate);

  // Convert to unified metrics
  const unifiedMetrics: UnifiedMetric[] = [
    ...gaMetrics.map((m) => ({
      id: `ga-${m.id}`,
      source: 'ga' as const,
      name: m.pagePath,
      date: m.metricDate,
      newUsers: m.newUsers,
      totalUsers: m.totalUsers,
    })),
    ...metaMetrics.map((m) => ({
      id: `meta-${m.id}`,
      source: 'meta' as const,
      name: m.campaignName,
      date: m.metricDate,
      spend: m.spend,
      addToCart: m.addToCart,
    })),
  ];

  const [tableData] = useState<UnifiedMetric[]>(unifiedMetrics);

  const dataFiltered = applyFilter({
    inputData: unifiedMetrics,
    comparator: getComparator(table.order, table.orderBy),
    filters: currentFilters,
    dateError,
  });

  const dataInPage = rowInPage(dataFiltered, table.page, table.rowsPerPage);

  const canReset =
    !!currentFilters.name ||
    currentFilters.source !== 'all' ||
    (!!currentFilters.startDate && !!currentFilters.endDate);

  const notFound = (!dataFiltered.length && canReset) || !dataFiltered.length;

  // Calculate totals
  const totalNewUsers = sumBy(gaMetrics, (m) => m.newUsers);
  const totalUsers = sumBy(gaMetrics, (m) => m.totalUsers);
  const totalSpend = sumBy(metaMetrics, (m) => m.spend);
  const totalAddToCart = sumBy(metaMetrics, (m) => m.addToCart);

  const getMetricCountBySource = (source: string) =>
    source === 'all'
      ? unifiedMetrics.length
      : unifiedMetrics.filter((m) => m.source === source).length;

  const TABS = [
    {
      value: 'all',
      label: 'All',
      color: 'default',
      count: getMetricCountBySource('all'),
      icon: null,
      customIcon: null,
    },
    {
      value: 'ga',
      label: 'Google Analytics',
      color: 'info',
      count: getMetricCountBySource('ga'),
      icon: 'socials:google',
      customIcon: null,
    },
    {
      value: 'meta',
      label: 'Meta Ads',
      color: 'success',
      count: getMetricCountBySource('meta'),
      icon: 'socials:facebook',
      customIcon: null,
    },
  ] as const;

  const handleFilterSource = useCallback(
    (_event: React.SyntheticEvent, newValue: string) => {
      table.onResetPage();
      updateFilters({source: newValue as 'all' | 'ga' | 'meta'});
    },
    [updateFilters, table]
  );

  // Prepare chart data - group metrics by date
  const metricsGroupedByDate = unifiedMetrics.reduce((acc, metric) => {
    const date = metric.date;
    if (!acc[date]) {
      acc[date] = {date, newUsers: 0, totalUsers: 0, spend: 0, addToCart: 0};
    }
    acc[date].newUsers += metric.newUsers || 0;
    acc[date].totalUsers += metric.totalUsers || 0;
    acc[date].spend += Number(metric.spend) || 0;
    acc[date].addToCart += metric.addToCart || 0;
    return acc;
  }, {} as Record<string, { date: string; newUsers: number; totalUsers: number; spend: number; addToCart: number }>);

  const sortedDates = Object.keys(metricsGroupedByDate).sort();
  const chartCategories = sortedDates.map((date) => fDate(date));

  // Chart options for metrics over time
  const metricsOverTimeChartOptions = useChart({
    colors: [theme.vars.palette.info.main, theme.vars.palette.success.main],
    stroke: {curve: 'smooth'},
    xaxis: {
      categories: chartCategories,
      tickAmount: Math.min(chartCategories.length - 1, 6),
      labels: {
        rotate: -45,
        rotateAlways: false,
        hideOverlappingLabels: true,
      },
    },
    legend: {show: true},
    tooltip: {
      x: {
        show: true,
      },
      y: {
        formatter: (value: number) => value.toLocaleString(),
      },
    },
  });

  const metricsOverTimeSeries = [
    {
      name: 'New Users',
      data: sortedDates.map((date) => metricsGroupedByDate[date].newUsers),
    },
    {
      name: 'Total Users',
      data: sortedDates.map((date) => metricsGroupedByDate[date].totalUsers),
    },
  ];

  // Chart options for spend and conversions over time
  const spendConversionChartOptions = useChart({
    colors: [theme.vars.palette.warning.main, theme.vars.palette.error.main],
    stroke: {curve: 'smooth'},
    xaxis: {
      categories: chartCategories,
      tickAmount: Math.min(chartCategories.length - 1, 6),
      labels: {
        rotate: -45,
        rotateAlways: false,
        hideOverlappingLabels: true,
      },
    },
    yaxis: {
      labels: {
        formatter: (value: number) => value.toFixed(2),
      },
    },
    legend: {show: true},
    tooltip: {
      x: {
        show: true,
      },
      y: {
        formatter: (value: number, {seriesIndex}: any) =>
          seriesIndex === 0 ? `£${value.toFixed(2)}` : value.toLocaleString(),
      },
    },
  });

  const spendConversionSeries = [
    {
      name: 'Spend',
      data: sortedDates.map((date) => metricsGroupedByDate[date].spend),
    },
    {
      name: 'Add to Cart',
      data: sortedDates.map((date) => metricsGroupedByDate[date].addToCart),
    },
  ];

  // Truncate very long event names for breadcrumbs
  const displayName = event.name.length > 50 ? `${event.name.substring(0, 50)}...` : event.name;

  return (
    <DashboardContent>
      <CustomBreadcrumbs
        heading="Details"
        backHref={paths.dashboard.events.list}
        links={[
          {name: 'Dashboard', href: paths.dashboard.root},
          {name: 'Events', href: paths.dashboard.events.list},
          {name: displayName},
        ]}
        sx={{mb: {xs: 3, md: 5}}}
      />

      <EventToolbar event={event} />

      <EventDetailsInfo event={event} />

      <Card>
        <Tabs
          value={tabs.value}
          onChange={tabs.onChange}
          sx={{
            px: 3,
            boxShadow: `inset 0 -2px 0 0 ${varAlpha(theme.vars.palette.grey['500Channel'], 0.08)}`,
          }}
        >
          <Tab value="overview" label="Overview"/>
          <Tab value="metrics" label="Metrics"/>
        </Tabs>

        {tabs.value === 'overview' && (
          <Box sx={{p: 3}}>
            <Card sx={{mb: 3, height: 108, display: 'flex', alignItems: 'center'}}>
              <Scrollbar>
                <Stack
                  divider={<Divider orientation="vertical" flexItem sx={{borderStyle: 'dashed'}}/>}
                  sx={{py: 2, flexDirection: 'row'}}
                >
                  <EventMetricAnalytic
                    title="New Users"
                    total={gaMetrics.length}
                    percent={gaMetrics.length > 0 ? 100 : 0}
                    value={totalNewUsers.toLocaleString()}
                    icon="solar:user-plus-bold"
                    color={theme.vars.palette.info.main}
                  />

                  <EventMetricAnalytic
                    title="Total Users"
                    total={gaMetrics.length}
                    percent={gaMetrics.length > 0 ? 100 : 0}
                    value={totalUsers.toLocaleString()}
                    icon="solar:users-group-rounded-bold-duotone"
                    color={theme.vars.palette.success.main}
                  />

                  <EventMetricAnalytic
                    title="Total Spend"
                    total={metaMetrics.length}
                    percent={metaMetrics.length > 0 ? 100 : 0}
                    value={`£${totalSpend.toLocaleString(undefined, {
                      minimumFractionDigits: 2,
                      maximumFractionDigits: 2,
                    })}`}
                    icon="custom:invoice-duotone"
                    color={theme.vars.palette.warning.main}
                  />

                  <EventMetricAnalytic
                    title="Add to Cart"
                    total={metaMetrics.length}
                    percent={metaMetrics.length > 0 ? 100 : 0}
                    value={totalAddToCart.toLocaleString()}
                    icon="solar:cart-plus-bold"
                    color={theme.vars.palette.error.main}
                  />
                </Stack>
              </Scrollbar>
            </Card>

            <Grid container spacing={3}>
              <Grid size={{xs: 12, md: 6}}>
                <Card>
                  <CardHeader title="User Metrics" subheader="New and total users over time"/>
                  <Chart
                    type="area"
                    series={metricsOverTimeSeries}
                    options={metricsOverTimeChartOptions}
                    slotProps={{loading: {p: 2.5}}}
                    sx={{
                      pl: 1,
                      py: 2.5,
                      pr: 2.5,
                      height: 364,
                    }}
                  />
                </Card>
              </Grid>

              <Grid size={{xs: 12, md: 6}}>
                <Card>
                  <CardHeader
                    title="Spend & Conversions"
                    subheader="Campaign spend and add to cart actions"
                  />
                  <Chart
                    type="area"
                    series={spendConversionSeries}
                    options={spendConversionChartOptions}
                    slotProps={{loading: {p: 2.5}}}
                    sx={{
                      pl: 1,
                      py: 2.5,
                      pr: 2.5,
                      height: 364,
                    }}
                  />
                </Card>
              </Grid>
            </Grid>
          </Box>
        )}

        {tabs.value === 'metrics' && (
          <Box>
            <Tabs
              value={currentFilters.source}
              onChange={handleFilterSource}
              sx={{
                px: {md: 2.5},
                boxShadow: `inset 0 -2px 0 0 ${varAlpha(theme.vars.palette.grey['500Channel'], 0.08)}`,
              }}
            >
              {TABS.map((tab) => (
                <Tab
                  key={tab.value}
                  value={tab.value}
                  label={
                    <Box sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                      {tab.icon && <Iconify icon={tab.icon} width={18}/>}
                      {tab.label}
                    </Box>
                  }
                  iconPosition="end"
                  icon={
                    <Label
                      variant={
                        ((tab.value === 'all' || tab.value === currentFilters.source) && 'filled') ||
                        'soft'
                      }
                      color={tab.color}
                    >
                      {tab.count}
                    </Label>
                  }
                />
              ))}
            </Tabs>

            <EventMetricTableToolbar
              filters={filters}
              dateError={dateError}
              onResetPage={table.onResetPage}
            />

            <Box sx={{position: 'relative'}}>
              <Scrollbar>
                <Table size={table.dense ? 'small' : 'medium'} sx={{minWidth: 960}}>
                  <TableHeadCustom
                    order={table.order}
                    orderBy={table.orderBy}
                    headCells={TABLE_HEAD}
                    onSort={table.onSort}
                  />

                  <TableBody>
                    {dataFiltered
                      .slice(
                        table.page * table.rowsPerPage,
                        table.page * table.rowsPerPage + table.rowsPerPage
                      )
                      .map((row) => (
                        <EventMetricTableRow key={row.id} row={row}/>
                      ))}

                    <TableNoData notFound={notFound}/>
                  </TableBody>
                </Table>
              </Scrollbar>
            </Box>

            <TablePaginationCustom
              page={table.page}
              dense={table.dense}
              count={dataFiltered.length}
              rowsPerPage={table.rowsPerPage}
              onPageChange={table.onChangePage}
              onChangeDense={table.onChangeDense}
              onRowsPerPageChange={table.onChangeRowsPerPage}
            />
          </Box>
        )}
      </Card>
    </DashboardContent>
  );
}

// ----------------------------------------------------------------------

type ApplyFilterProps = {
  dateError: boolean;
  inputData: UnifiedMetric[];
  filters: EventMetricTableFilters;
  comparator: (a: any, b: any) => number;
};

function applyFilter({inputData, comparator, filters, dateError}: ApplyFilterProps) {
  const {name, source, startDate, endDate} = filters;

  const stabilizedThis = inputData.map((el, index) => [el, index] as const);

  stabilizedThis.sort((a, b) => {
    const order = comparator(a[0], b[0]);
    if (order !== 0) return order;
    return a[1] - b[1];
  });

  inputData = stabilizedThis.map((el) => el[0]);

  if (name) {
    inputData = inputData.filter((metric) =>
      metric.name.toLowerCase().includes(name.toLowerCase())
    );
  }

  if (source !== 'all') {
    inputData = inputData.filter((metric) => metric.source === source);
  }

  if (!dateError) {
    if (startDate && endDate) {
      inputData = inputData.filter((metric) => fIsBetween(metric.date, startDate, endDate));
    }
  }

  return inputData;
}
