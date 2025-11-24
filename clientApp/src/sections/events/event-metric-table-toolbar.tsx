import type {UseSetStateReturn} from 'minimal-shared/hooks';
import type {EventMetricTableFilters} from './types';
import type {IDatePickerControl} from 'src/types/common';

import {useCallback} from 'react';

import Box from '@mui/material/Box';
import TextField from '@mui/material/TextField';
import InputAdornment from '@mui/material/InputAdornment';
import {DatePicker} from '@mui/x-date-pickers/DatePicker';
import {formHelperTextClasses} from '@mui/material/FormHelperText';

import {Iconify} from 'src/components/iconify';

// ----------------------------------------------------------------------

type Props = {
  dateError: boolean;
  onResetPage: () => void;
  filters: UseSetStateReturn<EventMetricTableFilters>;
};

export function EventMetricTableToolbar({filters, dateError, onResetPage}: Props) {
  const {state: currentFilters, setState: updateFilters} = filters;

  const handleFilterName = useCallback(
    (event: React.ChangeEvent<HTMLInputElement>) => {
      onResetPage();
      updateFilters({name: event.target.value});
    },
    [onResetPage, updateFilters]
  );

  const handleFilterStartDate = useCallback(
    (newValue: IDatePickerControl) => {
      onResetPage();
      updateFilters({startDate: newValue});
    },
    [onResetPage, updateFilters]
  );

  const handleFilterEndDate = useCallback(
    (newValue: IDatePickerControl) => {
      onResetPage();
      updateFilters({endDate: newValue});
    },
    [onResetPage, updateFilters]
  );

  return (
    <Box
      sx={{
        p: 2.5,
        gap: 2,
        display: 'flex',
        pr: {xs: 2.5, md: 1},
        flexDirection: {xs: 'column', md: 'row'},
        alignItems: {xs: 'flex-end', md: 'center'},
      }}
    >
      <DatePicker
        label="Start date"
        value={currentFilters.startDate}
        onChange={handleFilterStartDate}
        sx={{maxWidth: {md: 180}}}
      />

      <DatePicker
        label="End date"
        value={currentFilters.endDate}
        onChange={handleFilterEndDate}
        slotProps={{
          textField: {
            error: dateError,
            helperText: dateError ? 'End date must be later than start date' : null,
          },
        }}
        sx={{
          maxWidth: {md: 180},
          [`& .${formHelperTextClasses.root}`]: {
            bottom: {md: -40},
            position: {md: 'absolute'},
          },
        }}
      />

      <TextField
        fullWidth
        value={currentFilters.name}
        onChange={handleFilterName}
        placeholder="Search page path or campaign name..."
        slotProps={{
          input: {
            startAdornment: (
              <InputAdornment position="start">
                <Iconify icon="eva:search-fill" sx={{color: 'text.disabled'}} />
              </InputAdornment>
            ),
          },
        }}
      />
    </Box>
  );
}
