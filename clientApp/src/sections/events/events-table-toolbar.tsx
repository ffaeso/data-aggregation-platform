import type {UseSetStateReturn} from 'minimal-shared/hooks';
import type {IDatePickerControl} from 'src/types/common';

import {useCallback} from 'react';
import {usePopover} from 'minimal-shared/hooks';

import Box from '@mui/material/Box';
import MenuList from '@mui/material/MenuList';
import MenuItem from '@mui/material/MenuItem';
import TextField from '@mui/material/TextField';
import IconButton from '@mui/material/IconButton';
import InputAdornment from '@mui/material/InputAdornment';
import {DatePicker} from '@mui/x-date-pickers/DatePicker';
import {formHelperTextClasses} from '@mui/material/FormHelperText';

import {Iconify} from 'src/components/iconify';
import {CustomPopover} from 'src/components/custom-popover';

// ----------------------------------------------------------------------

type ShowTableFilters = {
  name: string;
  startDate: IDatePickerControl;
  endDate: IDatePickerControl;
};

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

type Props = {
  dateError: boolean;
  onResetPage: () => void;
  filters: UseSetStateReturn<ShowTableFilters>;
  tableData: Event[];
};

export function EventsTableToolbar({ filters, onResetPage, dateError, tableData }: Props) {
  const menuActions = usePopover();

  const { state: currentFilters, setState: updateFilters } = filters;

  const handleFilterName = useCallback(
    (event: React.ChangeEvent<HTMLInputElement>) => {
      onResetPage();
      updateFilters({ name: event.target.value });
    },
    [onResetPage, updateFilters]
  );

  const handleFilterStartDate = useCallback(
    (newValue: IDatePickerControl) => {
      onResetPage();
      updateFilters({ startDate: newValue });
    },
    [onResetPage, updateFilters]
  );

  const handleFilterEndDate = useCallback(
    (newValue: IDatePickerControl) => {
      onResetPage();
      updateFilters({ endDate: newValue });
    },
    [onResetPage, updateFilters]
  );

  const handleExportCSV = useCallback(() => {
    // Create CSV headers
    const headers = [
      'Event Name',
      'Description',
      'Campaign Start Date',
      'Campaign End Date',
      'Event Dates',
      'Linked Pages',
      'Meta Campaigns',
      'Created At',
      'Created By',
      'Updated At',
      'Updated By',
    ];

    // Create CSV rows
    const rows = tableData.map((event) => [
      event.name,
      event.description || '',
      new Date(event.campaignStartDate).toLocaleDateString(),
      new Date(event.campaignEndDate).toLocaleDateString(),
      event.eventDates?.map((d) => new Date(d).toLocaleDateString()).join('; ') || '',
      event.pagePaths.join('; '),
      event.campaigns.join('; '),
      new Date(event.createdAt).toLocaleString(),
      event.createdBy,
      new Date(event.updatedAt).toLocaleString(),
      event.updatedBy,
    ]);

    // Combine headers and rows
    const csvContent = [
      headers.join(','),
      ...rows.map((row) => row.map((cell) => `"${cell}"`).join(',')),
    ].join('\n');

    // Create blob and download
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);
    link.setAttribute('href', url);
    link.setAttribute('download', `events_${new Date().toISOString().split('T')[0]}.csv`);
    link.style.visibility = 'hidden';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);

    menuActions.onClose();
  }, [tableData, menuActions]);

  const handlePrint = useCallback(() => {
    window.print();
    menuActions.onClose();
  }, [menuActions]);

  const renderMenuActions = () => (
    <CustomPopover
      open={menuActions.open}
      anchorEl={menuActions.anchorEl}
      onClose={menuActions.onClose}
      slotProps={{ arrow: { placement: 'right-top' } }}
    >
      <MenuList>
        <MenuItem onClick={handlePrint}>
          <Iconify icon="solar:printer-minimalistic-bold" />
          Print
        </MenuItem>

        <MenuItem onClick={handleExportCSV}>
          <Iconify icon="solar:export-bold" />
          Export
        </MenuItem>
      </MenuList>
    </CustomPopover>
  );

  return (
    <>
      <Box
        sx={{
          p: 2.5,
          gap: 2,
          display: 'flex',
          pr: { xs: 2.5, md: 1 },
          flexDirection: { xs: 'column', md: 'row' },
          alignItems: { xs: 'flex-end', md: 'center' },
        }}
      >
        <DatePicker
          label="Start date"
          value={currentFilters.startDate}
          onChange={handleFilterStartDate}
          format="DD/MM/YYYY"
          sx={{ maxWidth: { md: 200 } }}
        />

        <DatePicker
          label="End date"
          value={currentFilters.endDate}
          onChange={handleFilterEndDate}
          format="DD/MM/YYYY"
          slotProps={{
            textField: {
              error: dateError,
              helperText: dateError ? 'End date must be later than start date' : null,
            },
          }}
          sx={{
            maxWidth: { md: 200 },
            [`& .${formHelperTextClasses.root}`]: {
              position: { md: 'absolute' },
              bottom: { md: -40 },
            },
          }}
        />

        <Box
          sx={{
            gap: 2,
            width: 1,
            flexGrow: 1,
            display: 'flex',
            alignItems: 'center',
          }}
        >
          <TextField
            fullWidth
            value={currentFilters.name}
            onChange={handleFilterName}
            placeholder="Search by event name, pages, campaigns..."
            slotProps={{
              input: {
                startAdornment: (
                  <InputAdornment position="start">
                    <Iconify icon="eva:search-fill" sx={{ color: 'text.disabled' }} />
                  </InputAdornment>
                ),
              },
            }}
          />

          <IconButton onClick={menuActions.onOpen}>
            <Iconify icon="eva:more-vertical-fill" />
          </IconButton>
        </Box>
      </Box>

      {renderMenuActions()}
    </>
  );
}
