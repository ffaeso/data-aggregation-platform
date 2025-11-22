import type {IDatePickerControl} from 'src/types/common';
import type {TableHeadCellProps} from 'src/components/table';

import {useState, useEffect, useCallback} from 'react';
import {useBoolean, useSetState} from 'minimal-shared/hooks';

import Box from '@mui/material/Box';
import Card from '@mui/material/Card';
import Table from '@mui/material/Table';
import Button from '@mui/material/Button';
import Tooltip from '@mui/material/Tooltip';
import TableRow from '@mui/material/TableRow';
import TableBody from '@mui/material/TableBody';
import TableCell from '@mui/material/TableCell';
import IconButton from '@mui/material/IconButton';

import {paths} from 'src/routes/paths';
import {RouterLink} from 'src/routes/components';

import {fIsAfter} from 'src/utils/format-time';

import axios, {endpoints} from 'src/lib/axios';
import {DashboardContent} from 'src/layouts/dashboard';

import {toast} from 'src/components/snackbar';
import {Iconify} from 'src/components/iconify';
import {Scrollbar} from 'src/components/scrollbar';
import {ConfirmDialog} from 'src/components/custom-dialog';
import {CustomBreadcrumbs} from 'src/components/custom-breadcrumbs';
import {
  useTable,
  emptyRows,
  rowInPage,
  TableNoData,
  getComparator,
  TableEmptyRows,
  TableHeadCustom,
  TableSelectedAction,
  TablePaginationCustom,
} from 'src/components/table';

import {EventsTableRow} from '../events-table-row';
import {EventsTableToolbar} from '../events-table-toolbar';
import {EventsTableFiltersResult} from '../events-table-filters-result';

// ----------------------------------------------------------------------

type Event = {
  id: string;
  name: string;
  description: string;
  campaignStartDate: string;
  campaignEndDate: string;
  eventDates?: string[];
  pagePaths: string[];
  campaigns: string[];
  createdAt: string;
  createdBy: string;
  updatedAt: string;
  updatedBy: string;
};

type ShowTableFilters = {
  name: string;
  startDate: IDatePickerControl;
  endDate: IDatePickerControl;
};

const TABLE_HEAD: TableHeadCellProps[] = [
  {id: 'name', label: 'Event Name', width: 180},
  {id: 'campaignDates', label: 'Campaign Period', width: 150},
  {id: 'eventDates', label: 'Event Dates', width: 120},
  {
    id: 'pagePaths',
    label: (
      <Box sx={{display: 'flex', alignItems: 'center', gap: 0.5}}>
        Linked/Related Pages
        <Tooltip title="The system will aggregate and display GA4 metrics based on these page paths">
          <Iconify icon="eva:info-outline" width={16} sx={{color: 'text.secondary'}}/>
        </Tooltip>
      </Box>
    ),
    width: 180,
  },
  {
    id: 'campaigns',
    label: (
      <Box sx={{display: 'flex', alignItems: 'center', gap: 0.5}}>
        Meta Campaigns
        <Tooltip title="The system will aggregate and display Meta advertising metrics based on these campaign names">
          <Iconify icon="eva:info-outline" width={16} sx={{color: 'text.secondary'}}/>
        </Tooltip>
      </Box>
    ),
    width: 180,
  },
  {id: '', width: 88},
];

// ----------------------------------------------------------------------

export default function EventsListView() {
  const table = useTable({defaultOrderBy: 'name'});

  const confirmDialog = useBoolean();

  const [tableData, setTableData] = useState<Event[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const fetchShows = async () => {
      try {
        setIsLoading(true);
        const response = await axios.get(endpoints.events.list);
        setTableData(Array.isArray(response.data) ? response.data : []);
      } catch (error) {
        console.error('Failed to fetch events:', error);
        const errorMessage = error instanceof Error ? error.message : 'Failed to load events';
        toast.error(errorMessage);
        setTableData([]);
      } finally {
        setIsLoading(false);
      }
    };

    fetchShows();
  }, []);

  const filters = useSetState<ShowTableFilters>({
    name: '',
    startDate: null,
    endDate: null,
  });
  const {state: currentFilters} = filters;

  const dateError = fIsAfter(currentFilters.startDate, currentFilters.endDate);

  const dataFiltered = applyFilter({
    inputData: tableData,
    comparator: getComparator(table.order, table.orderBy),
    filters: currentFilters,
    dateError,
  });

  const dataInPage = rowInPage(dataFiltered, table.page, table.rowsPerPage);

  const canReset =
    !!currentFilters.name || (!!currentFilters.startDate && !!currentFilters.endDate);

  const notFound = (!dataFiltered.length && canReset) || !dataFiltered.length;

  const handleDeleteRow = useCallback(
    async (id: string) => {
      try {
        await axios.delete(endpoints.events.delete(id));

        const deleteRow = tableData.filter((row) => row.id !== id);
        toast.success('Event deleted successfully!');
        setTableData(deleteRow);
        table.onUpdatePageDeleteRow(dataInPage.length);
      } catch (error) {
        console.error('Failed to delete event:', error);
        const errorMessage = error instanceof Error ? error.message : 'Failed to delete event';
        toast.error(errorMessage);
      }
    },
    [dataInPage.length, table, tableData]
  );

  const handleDeleteRows = useCallback(async () => {
    try {
      await Promise.all(
        table.selected.map((id) => axios.delete(endpoints.events.delete(id)))
      );

      const deleteRows = tableData.filter((row) => !table.selected.includes(row.id));
      toast.success('Events deleted successfully!');
      setTableData(deleteRows);
      table.onUpdatePageDeleteRows(dataInPage.length, dataFiltered.length);
    } catch (error) {
      console.error('Failed to delete events:', error);
      const errorMessage = error instanceof Error ? error.message : 'Failed to delete events';
      toast.error(errorMessage);
    }
  }, [dataFiltered.length, dataInPage.length, table, tableData]);

  const renderConfirmDialog = () => (
    <ConfirmDialog
      open={confirmDialog.value}
      onClose={confirmDialog.onFalse}
      title="Delete"
      content={
        <>
          Are you sure you want to delete <strong>{table.selected.length}</strong> event(s)?
        </>
      }
      action={
        <Button
          variant="contained"
          color="error"
          onClick={() => {
            handleDeleteRows();
            confirmDialog.onFalse();
          }}
        >
          Delete
        </Button>
      }
    />
  );

  return (
    <>
      <DashboardContent maxWidth="xl">
        <CustomBreadcrumbs
          heading="Events"
          links={[
            {name: 'Dashboard', href: paths.dashboard.root},
            {name: 'Events', href: paths.dashboard.events.list},
            {name: 'List'},
          ]}
          action={
            <Button
              component={RouterLink}
              href={paths.dashboard.events.new}
              variant="contained"
              startIcon={<Iconify icon="mingcute:add-line"/>}
            >
              Add event
            </Button>
          }
          sx={{mb: {xs: 3, md: 5}}}
        />

        <Card>
          <EventsTableToolbar
            filters={filters}
            onResetPage={table.onResetPage}
            dateError={dateError}
            tableData={dataFiltered}
          />

          {canReset && (
            <EventsTableFiltersResult
              filters={filters}
              totalResults={dataFiltered.length}
              onResetPage={table.onResetPage}
              sx={{p: 2.5, pt: 0}}
            />
          )}

          <Box sx={{position: 'relative'}}>
            <TableSelectedAction
              dense={table.dense}
              numSelected={table.selected.length}
              rowCount={dataFiltered.length}
              onSelectAllRows={(checked) =>
                table.onSelectAllRows(
                  checked,
                  dataFiltered.map((row) => row.id)
                )
              }
              action={
                <Tooltip title="Delete">
                  <IconButton color="primary" onClick={confirmDialog.onTrue}>
                    <Iconify icon="solar:trash-bin-trash-bold"/>
                  </IconButton>
                </Tooltip>
              }
            />

            <Scrollbar sx={{minHeight: 444}}>
              <Table size={table.dense ? 'small' : 'medium'} sx={{minWidth: 960}}>
                <TableHeadCustom
                  order={table.order}
                  orderBy={table.orderBy}
                  headCells={TABLE_HEAD}
                  rowCount={dataFiltered.length}
                  numSelected={table.selected.length}
                  onSort={table.onSort}
                  onSelectAllRows={(checked) =>
                    table.onSelectAllRows(
                      checked,
                      dataFiltered.map((row) => row.id)
                    )
                  }
                />

                <TableBody>
                  {isLoading ? (
                    <TableRow>
                      <TableCell colSpan={TABLE_HEAD.length} align="center" sx={{py: 10}}>
                        Loading shows...
                      </TableCell>
                    </TableRow>
                  ) : (
                    <>
                      {dataFiltered
                        .slice(
                          table.page * table.rowsPerPage,
                          table.page * table.rowsPerPage + table.rowsPerPage
                        )
                        .map((row) => (
                          <EventsTableRow
                            key={row.id}
                            row={row}
                            selected={table.selected.includes(row.id)}
                            onSelectRow={() => table.onSelectRow(row.id)}
                            onDeleteRow={() => handleDeleteRow(row.id)}
                          />
                        ))}

                      <TableEmptyRows
                        height={table.dense ? 56 : 56 + 20}
                        emptyRows={emptyRows(table.page, table.rowsPerPage, dataFiltered.length)}
                      />

                      <TableNoData notFound={notFound}/>
                    </>
                  )}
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
        </Card>
      </DashboardContent>

      {renderConfirmDialog()}
    </>
  );
}

// ----------------------------------------------------------------------

type ApplyFilterProps = {
  inputData: Event[];
  comparator: (a: any, b: any) => number;
  filters: ShowTableFilters;
  dateError: boolean;
};

function applyFilter({inputData, comparator, filters, dateError}: ApplyFilterProps) {
  const {name, startDate, endDate} = filters;

  const stabilizedThis = inputData.map((el, index) => [el, index] as const);

  stabilizedThis.sort((a, b) => {
    const order = comparator(a[0], b[0]);
    if (order !== 0) return order;
    return a[1] - b[1];
  });

  inputData = stabilizedThis.map((el) => el[0]);

  if (name) {
    inputData = inputData.filter((show) => {
      const searchTerm = name.toLowerCase();
      return (
        show.name.toLowerCase().includes(searchTerm) ||
        show.pagePaths.some((path) => path.toLowerCase().includes(searchTerm)) ||
        show.campaigns.some((campaign) => campaign.toLowerCase().includes(searchTerm))
      );
    });
  }

  // Date range filtering: show event if any date (campaign period or event dates) falls within range
  if (!dateError && startDate && endDate) {
    inputData = inputData.filter((show) => {
      const filterStart = startDate.toDate();
      const filterEnd = endDate.toDate();

      // Check if campaign period overlaps with filter range
      const campaignStart = new Date(show.campaignStartDate);
      const campaignEnd = new Date(show.campaignEndDate);

      const campaignOverlaps =
        (campaignStart <= filterEnd && campaignEnd >= filterStart);

      // Check if any event date falls within filter range
      const hasEventDateInRange = show.eventDates?.some((dateStr) => {
        const eventDate = new Date(dateStr);
        return eventDate >= filterStart && eventDate <= filterEnd;
      }) || false;

      return campaignOverlaps || hasEventDateInRange;
    });
  }

  return inputData;
}
