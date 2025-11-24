import type {EventFormData} from './types';

import * as z from 'zod';
import {isAxiosError} from 'axios';
import {useBoolean} from 'minimal-shared/hooks';
import {zodResolver} from '@hookform/resolvers/zod';
import {useForm, useFieldArray} from 'react-hook-form';
import {useRef, useState, useEffect, useCallback} from 'react';

import Box from '@mui/material/Box';
import Card from '@mui/material/Card';
import Chip from '@mui/material/Chip';
import Stack from '@mui/material/Stack';
import Button from '@mui/material/Button';
import Divider from '@mui/material/Divider';
import Tooltip from '@mui/material/Tooltip';
import Collapse from '@mui/material/Collapse';
import IconButton from '@mui/material/IconButton';
import CardHeader from '@mui/material/CardHeader';
import InputAdornment from '@mui/material/InputAdornment';
import CircularProgress from '@mui/material/CircularProgress';

import {paths} from 'src/routes/paths';
import {useRouter} from 'src/routes/hooks';

import axios, {endpoints} from 'src/lib/axios';

import {toast} from 'src/components/snackbar';
import {Iconify} from 'src/components/iconify';
import {Form, Field} from 'src/components/hook-form';

// ----------------------------------------------------------------------

export type EventCreateSchemaType = z.infer<typeof EventCreateSchema>;

export const EventCreateSchema = z.object({
  name: z.string().min(1, {message: 'Event name is required!'}),
  description: z.string().optional(),
  campaignStartDate: z.coerce.date().or(z.null()),
  campaignEndDate: z.coerce.date().or(z.null()),
  eventDates: z.array(z.object({date: z.coerce.date()})).optional(),
  pagePaths: z.string().array().min(1, {message: 'At least one page path is required!'}),
  campaigns: z.string().array().min(1, {message: 'At least one campaign is required!'}),
}).refine((data) => data.campaignStartDate !== null, {
  message: 'Campaign start date is required!',
  path: ['campaignStartDate'],
}).refine((data) => data.campaignEndDate !== null, {
  message: 'Campaign end date is required!',
  path: ['campaignEndDate'],
}).refine((data) => !data.campaignStartDate || !data.campaignEndDate || data.campaignStartDate <= data.campaignEndDate, {
  message: 'End date must be on or after start date',
  path: ['campaignEndDate'],
});

// ----------------------------------------------------------------------

type Props = {
  currentEvent?: EventFormData;
};

export function EventsCreateEditForm({currentEvent}: Props) {
  const router = useRouter();

  const openDetails = useBoolean(true);
  const openLinks = useBoolean(true);

  const [pagePathOptions, setPagePathOptions] = useState<string[]>([]);
  const [campaignOptions, setCampaignOptions] = useState<string[]>([]);
  const [loadingPagePaths, setLoadingPagePaths] = useState(false);
  const [loadingCampaigns, setLoadingCampaigns] = useState(false);
  const [checkingName, setCheckingName] = useState(false);
  const [nameAvailable, setNameAvailable] = useState<boolean | null>(null);

  const pagePathDebounceRef = useRef<NodeJS.Timeout | null>(null);
  const campaignDebounceRef = useRef<NodeJS.Timeout | null>(null);
  const nameCheckDebounceRef = useRef<NodeJS.Timeout | null>(null);

  const defaultValues: EventCreateSchemaType = {
    name: '',
    description: '',
    campaignStartDate: null as any,
    campaignEndDate: null as any,
    eventDates: [],
    pagePaths: [],
    campaigns: [],
  };

  const methods = useForm({
    mode: 'all',
    resolver: zodResolver(EventCreateSchema),
    defaultValues,
    values: currentEvent ? {
      name: currentEvent.name,
      description: currentEvent.description || '',
      campaignStartDate: new Date(currentEvent.campaignStartDate),
      campaignEndDate: new Date(currentEvent.campaignEndDate),
      eventDates: currentEvent.eventDates?.map((date) => ({date: new Date(date)})) || [],
      pagePaths: currentEvent.pagePaths,
      campaigns: currentEvent.campaigns,
    } : undefined,
  });

  const {
    reset,
    watch,
    handleSubmit,
    formState: {isSubmitting, errors},
  } = methods;

  // Debug: log currentEvent when it changes
  useEffect(() => {
    if (currentEvent) {
      console.log('Current event loaded:', currentEvent);
    }
  }, [currentEvent]);

  const eventName = watch('name');
  const description = watch('description');
  const campaignStartDate = watch('campaignStartDate');
  const campaignEndDate = watch('campaignEndDate');

  const {fields, append, remove} = useFieldArray({
    control: methods.control,
    name: 'eventDates',
  });

  const onSubmit = handleSubmit(async (data) => {
    try {
      const payload = {
        ...data,
        eventDates: data.eventDates?.map((item) => item.date) || [],
      };

      if (currentEvent?.id) {
        await axios.put(endpoints.events.details(currentEvent.id), payload);
        toast.success('Update success!');
      } else {
        await axios.post(endpoints.events.list, payload);
        toast.success('Create success!');
      }
      reset();
      router.push(paths.dashboard.events.list);
    } catch (error) {
      console.error(error);
      let errorMessage = 'Failed to save event';
      if (isAxiosError(error) && error.response?.data) {
        const responseData = error.response.data;
        errorMessage = responseData.errorMessage || responseData.message || errorMessage;
      } else if (error instanceof Error) {
        errorMessage = error.message;
      }
      toast.error(errorMessage);
    }
  });

  const handleSearchPagePaths = useCallback((inputValue: string) => {
    // Clear existing timeout
    if (pagePathDebounceRef.current) {
      clearTimeout(pagePathDebounceRef.current);
    }

    if (!inputValue) {
      setPagePathOptions([]);
      setLoadingPagePaths(false);
      return;
    }

    setLoadingPagePaths(true);

    // Set new timeout for 300ms
    pagePathDebounceRef.current = setTimeout(async () => {
      try {
        const response = await axios.get(endpoints.suggestions.pagePaths, {
          params: { query: inputValue },
        });
        setPagePathOptions(response.data || []);
      } catch (error) {
        console.error('Failed to fetch page path suggestions:', error);
        setPagePathOptions([]);
      } finally {
        setLoadingPagePaths(false);
      }
    }, 300);
  }, []);

  const handleSearchCampaigns = useCallback((inputValue: string) => {
    // Clear existing timeout
    if (campaignDebounceRef.current) {
      clearTimeout(campaignDebounceRef.current);
    }

    if (!inputValue) {
      setCampaignOptions([]);
      setLoadingCampaigns(false);
      return;
    }

    setLoadingCampaigns(true);

    // Set new timeout for 300ms
    campaignDebounceRef.current = setTimeout(async () => {
      try {
        const response = await axios.get(endpoints.suggestions.campaignNames, {
          params: { query: inputValue },
        });
        setCampaignOptions(response.data || []);
      } catch (error) {
        console.error('Failed to fetch campaign suggestions:', error);
        setCampaignOptions([]);
      } finally {
        setLoadingCampaigns(false);
      }
    }, 300);
  }, []);

  const handleCheckEventName = useCallback((inputValue: string) => {
    // Clear existing timeout
    if (nameCheckDebounceRef.current) {
      clearTimeout(nameCheckDebounceRef.current);
    }

    // Skip check if name is empty
    if (!inputValue || inputValue.trim() === '') {
      setNameAvailable(null);
      setCheckingName(false);
      return;
    }

    // Skip check if editing and name hasn't changed from original
    if (currentEvent && inputValue === currentEvent.name) {
      setNameAvailable(null);
      setCheckingName(false);
      return;
    }

    setCheckingName(true);
    setNameAvailable(null);

    // Set new timeout for 500ms
    nameCheckDebounceRef.current = setTimeout(async () => {
      try {
        const response = await axios.get(endpoints.events.checkName, {
          params: { name: inputValue },
        });
        setNameAvailable(response.data.available);
      } catch (error) {
        console.error('Failed to check event name availability:', error);
        setNameAvailable(null);
      } finally {
        setCheckingName(false);
      }
    }, 500);
  }, [currentEvent]);

  useEffect(() => {
    if (eventName !== undefined) {
      handleCheckEventName(eventName);
    }
  }, [eventName, handleCheckEventName]);

  const renderCollapseButton = (value: boolean, onToggle: () => void) => (
    <IconButton onClick={onToggle}>
      <Iconify icon={value ? 'eva:arrow-ios-downward-fill' : 'eva:arrow-ios-forward-fill'} />
    </IconButton>
  );

  const renderDetails = () => (
    <Card>
      <CardHeader
        title="Details"
        subheader="Event name, description, and dates..."
        action={renderCollapseButton(openDetails.value, openDetails.onToggle)}
        sx={{ mb: 3 }}
      />

      <Collapse in={openDetails.value}>
        <Divider />

        <Stack spacing={3} sx={{ p: 3 }}>
          <Box>
            <Box
              sx={
                !checkingName && nameAvailable === true
                  ? {
                    '& .MuiOutlinedInput-root': {
                      backgroundColor: 'transparent',
                      '& fieldset': {
                        borderColor: 'success.main',
                      },
                      '&:hover fieldset': {
                        borderColor: 'success.main',
                      },
                      '&.Mui-focused fieldset': {
                        borderColor: 'success.main',
                      },
                      '& input': {
                        backgroundColor: 'transparent !important',
                      },
                    },
                    '& .MuiFormHelperText-root': {
                      color: 'success.main',
                    },
                  }
                  : undefined
              }
            >
              <Field.Text
                name="name"
                label="Event name"
                slotProps={{
                  htmlInput: {
                    maxLength: 255,
                  },
                  input: {
                    endAdornment: (
                      <InputAdornment position="end">
                        {checkingName && <CircularProgress size={20}/>}
                        {!checkingName && nameAvailable === true && (
                          <Iconify icon="eva:checkmark-fill" sx={{color: 'success.main', width: 20, height: 20}}/>
                        )}
                        {!checkingName && nameAvailable === false && (
                          <Iconify icon="solar:close-circle-bold" sx={{color: 'error.main', width: 20, height: 20}}/>
                        )}
                      </InputAdornment>
                    ),
                  },
                }}
                helperText={
                  checkingName
                    ? 'Checking availability...'
                    : nameAvailable === true
                    ? 'This name is available'
                    : nameAvailable === false
                    ? 'This name is already in use'
                    : errors.name?.message || ' '
                }
                error={!!errors.name || (!checkingName && nameAvailable === false)}
              />
            </Box>
            <Box sx={{display: 'flex', justifyContent: 'flex-end', px: 1.75, mt: -2.5}}>
              <Box component="span" sx={{color: 'text.secondary', fontSize: '0.75rem'}}>
                {eventName?.length ?? 0} / 255
              </Box>
            </Box>
          </Box>

          <Box>
            <Field.Text
              name="description"
              label="Description"
              multiline
              rows={4}
              slotProps={{
                htmlInput: {
                  maxLength: 1000,
                },
              }}
              helperText=" "
            />
            <Box sx={{display: 'flex', justifyContent: 'flex-end', px: 1.75, mt: -2.5}}>
              <Box component="span" sx={{color: 'text.secondary', fontSize: '0.75rem'}}>
                {description?.length ?? 0} / 1000
              </Box>
            </Box>
          </Box>

          <Box sx={{display: 'flex', gap: 2}}>
            <Field.DatePicker
              name="campaignStartDate"
              label="Campaign start date"
              format="DD/MM/YYYY"
              slotProps={{
                textField: {
                  fullWidth: true,
                  error: !!errors.campaignStartDate || (!!campaignStartDate && !!campaignEndDate && campaignStartDate > campaignEndDate),
                  helperText: errors.campaignStartDate?.message || (campaignStartDate && campaignEndDate && campaignStartDate > campaignEndDate ? 'Start date must be before or equal to end date' : ' '),
                },
              }}
            />

            <Field.DatePicker
              name="campaignEndDate"
              label="Campaign end date"
              format="DD/MM/YYYY"
              slotProps={{
                textField: {
                  fullWidth: true,
                  error: !!errors.campaignEndDate,
                  helperText: errors.campaignEndDate?.message || ' ',
                },
              }}
            />
          </Box>

          <Box>
            <Box component="span" sx={{typography: 'subtitle2', mb: 1.5, display: 'block'}}>
              Event Dates (Optional)
            </Box>

            {fields.length > 0 && (
              <Stack spacing={2} sx={{mb: 2}}>
                {fields.map((field, index) => (
                  <Box key={field.id} sx={{display: 'flex', gap: 1.5, alignItems: 'flex-end'}}>
                    <Field.DatePicker
                      name={`eventDates[${index}].date`}
                      label={`Event date ${index + 1}`}
                      format="DD/MM/YYYY"
                      slotProps={{
                        textField: {
                          fullWidth: true,
                        },
                      }}
                    />
                    <Button
                      size="small"
                      color="error"
                      startIcon={<Iconify icon="solar:trash-bin-trash-bold"/>}
                      onClick={() => remove(index)}
                      sx={{flexShrink: 0, mb: 0.25}}
                    >
                      Remove
                    </Button>
                  </Box>
                ))}
              </Stack>
            )}

            <Button
              size="small"
              color="primary"
              startIcon={<Iconify icon="mingcute:add-line"/>}
              onClick={() => append({date: new Date()})}
              sx={{flexShrink: 0}}
            >
              Add event dates
            </Button>
          </Box>
        </Stack>
      </Collapse>
    </Card>
  );

  const renderLinks = () => (
    <Card>
      <CardHeader
        title="Analytics & Metrics"
        subheader="Link pages and campaigns to aggregate performance metrics for this event"
        action={renderCollapseButton(openLinks.value, openLinks.onToggle)}
        sx={{ mb: 3 }}
      />

      <Collapse in={openLinks.value}>
        <Divider />

        <Stack spacing={3} sx={{ p: 3 }}>
          <Box>
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5, mb: 1 }}>
              <Box component="span" sx={{ typography: 'subtitle2' }}>
                Linked/Related Pages
              </Box>
              <Tooltip title="Select page paths to aggregate GA4 metrics. The system will combine analytics data from all linked pages for this event.">
                <Box sx={{ display: 'inline-flex', alignItems: 'center' }}>
                  <Iconify icon="eva:info-outline" width={16} sx={{ color: 'text.secondary' }} />
                </Box>
              </Tooltip>
            </Box>
            <Field.Autocomplete
              name="pagePaths"
              label=""
              placeholder="+ Add page path"
              multiple
              freeSolo
              disableCloseOnSelect
              loading={loadingPagePaths}
              options={pagePathOptions}
              getOptionLabel={(option) => option}
              onInputChange={(event, newInputValue) => {
                handleSearchPagePaths(newInputValue);
              }}
              renderTags={(value, getTagProps) =>
                value.map((option, index) => {
                  const label = option.length > 32 ? `${option.substring(0, 32)}...` : option;
                  return (
                    <Chip
                      {...getTagProps({index})}
                      key={option}
                      label={label}
                      color="info"
                      variant="soft"
                      sx={{maxWidth: 250}}
                    />
                  );
                })
              }
              slotProps={{
                chip: { color: 'info', variant: 'soft' },
              }}
            />
          </Box>

          <Box>
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5, mb: 1 }}>
              <Box component="span" sx={{ typography: 'subtitle2' }}>
                Meta Campaigns
              </Box>
              <Tooltip title="Select Meta campaigns to aggregate advertising metrics. The system will combine spend, conversions, and performance data from all linked campaigns.">
                <Box sx={{ display: 'inline-flex', alignItems: 'center' }}>
                  <Iconify icon="eva:info-outline" width={16} sx={{ color: 'text.secondary' }} />
                </Box>
              </Tooltip>
            </Box>
            <Field.Autocomplete
              name="campaigns"
              label=""
              placeholder="+ Add campaign"
              multiple
              freeSolo
              disableCloseOnSelect
              loading={loadingCampaigns}
              options={campaignOptions}
              getOptionLabel={(option) => option}
              onInputChange={(event, newInputValue) => {
                handleSearchCampaigns(newInputValue);
              }}
              renderTags={(value, getTagProps) =>
                value.map((option, index) => {
                  const label = option.length > 32 ? `${option.substring(0, 32)}...` : option;
                  return (
                    <Chip
                      {...getTagProps({index})}
                      key={option}
                      label={label}
                      color="success"
                      variant="soft"
                      sx={{maxWidth: 250}}
                    />
                  );
                })
              }
              slotProps={{
                chip: { color: 'success', variant: 'soft' },
              }}
            />
          </Box>
        </Stack>
      </Collapse>
    </Card>
  );

  const renderActions = () => {
    const isNameTaken = !currentEvent && nameAvailable === false;

    return (
      <Box
        sx={{
          display: 'flex',
          flexWrap: 'wrap',
          alignItems: 'center',
          justifyContent: 'flex-end',
        }}
      >
        <Button
          type="submit"
          variant="contained"
          size="large"
          loading={isSubmitting}
          disabled={isNameTaken || checkingName}
        >
          {!currentEvent ? 'Create event' : 'Save changes'}
        </Button>
      </Box>
    );
  };

  return (
    <Form methods={methods} onSubmit={onSubmit}>
      <Stack spacing={5}>
        {renderDetails()}
        {renderLinks()}
        {renderActions()}
      </Stack>
    </Form>
  );
}
