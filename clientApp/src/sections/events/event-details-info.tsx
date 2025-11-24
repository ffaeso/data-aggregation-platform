import type {Event} from './types';

import {useState} from 'react';

import Box from '@mui/material/Box';
import Card from '@mui/material/Card';
import Chip from '@mui/material/Chip';
import Link from '@mui/material/Link';
import Stack from '@mui/material/Stack';
import Tooltip from '@mui/material/Tooltip';
import Divider from '@mui/material/Divider';
import Typography from '@mui/material/Typography';

import {fDate} from 'src/utils/format-time';

import {Label} from 'src/components/label';
import {Iconify} from 'src/components/iconify';

// ----------------------------------------------------------------------

type Props = {
  event: Event;
};

const NAME_CHAR_LIMIT = 100;
const DESCRIPTION_CHAR_LIMIT = 150;

export function EventDetailsInfo({event}: Props) {
  const [expandedName, setExpandedName] = useState(false);
  const [expandedDescription, setExpandedDescription] = useState(false);

  const shouldTruncateName = event.name.length > NAME_CHAR_LIMIT;
  const shouldTruncateDescription =
    event.description && event.description.length > DESCRIPTION_CHAR_LIMIT;

  const displayName = shouldTruncateName && !expandedName
    ? `${event.name.substring(0, NAME_CHAR_LIMIT)}...`
    : event.name;

  const displayDescription =
    event.description &&
    (shouldTruncateDescription && !expandedDescription
      ? `${event.description.substring(0, DESCRIPTION_CHAR_LIMIT)}...`
      : event.description);

  return (
    <Card sx={{p: 3, mb: {xs: 3, md: 5}}}>
      <Stack spacing={3}>
        {/* Event Name */}
        <Box>
          <Typography
            variant="h6"
            sx={{
              mb: 1,
              wordBreak: 'break-word',
              overflowWrap: 'break-word',
            }}
          >
            {displayName}
            {shouldTruncateName && (
              <Link
                component="button"
                variant="body2"
                onClick={() => setExpandedName(!expandedName)}
                sx={{ml: 1, verticalAlign: 'baseline'}}
              >
                {expandedName ? 'Show less' : 'Show more'}
              </Link>
            )}
          </Typography>
          {event.description && (
            <Typography
              variant="body2"
              sx={{
                color: 'text.secondary',
                wordBreak: 'break-word',
                overflowWrap: 'break-word',
              }}
            >
              {displayDescription}
              {shouldTruncateDescription && (
                <Link
                  component="button"
                  variant="body2"
                  onClick={() => setExpandedDescription(!expandedDescription)}
                  sx={{ml: 1}}
                >
                  {expandedDescription ? 'Show less' : 'Show more'}
                </Link>
              )}
            </Typography>
          )}
        </Box>

        <Divider sx={{borderStyle: 'dashed'}} />

        {/* Campaign Period and Event Dates */}
        <Box sx={{display: 'flex', gap: 4, flexWrap: 'wrap'}}>
          <Box sx={{minWidth: 200}}>
            <Box sx={{display: 'flex', alignItems: 'center', gap: 1, mb: 1}}>
              <Iconify icon="solar:calendar-date-bold" width={20} />
              <Typography variant="subtitle2">Campaign Period</Typography>
            </Box>
            <Typography variant="body2" sx={{color: 'text.secondary'}}>
              {fDate(event.campaignStartDate)} - {fDate(event.campaignEndDate)}
            </Typography>
          </Box>

          {event.eventDates && event.eventDates.length > 0 && (
            <Box sx={{flexGrow: 1}}>
              <Box sx={{display: 'flex', alignItems: 'center', gap: 1, mb: 1}}>
                <Iconify icon="solar:calendar-date-bold" width={20} />
                <Typography variant="subtitle2">Event Dates</Typography>
              </Box>
              <Box sx={{display: 'flex', flexWrap: 'wrap', gap: 0.5}}>
                {event.eventDates.map((date, index) => (
                  <Chip key={index} label={fDate(date)} size="small" variant="soft" />
                ))}
              </Box>
            </Box>
          )}
        </Box>

        <Divider sx={{borderStyle: 'dashed'}} />

        {/* Linked Pages */}
        <Box>
          <Box sx={{display: 'flex', alignItems: 'center', gap: 1, mb: 1}}>
            <Iconify icon="eva:link-2-fill" width={20} />
            <Typography variant="subtitle2">Linked Pages</Typography>
            <Label variant="soft" color="default">
              {event.pagePaths.length}
            </Label>
          </Box>
          <Box sx={{display: 'flex', flexWrap: 'wrap', gap: 0.5}}>
            {event.pagePaths.map((path) => (
              <Tooltip key={path} title={path.length > 40 ? path : ''} arrow>
                <Chip
                  label={path.length > 40 ? `${path.substring(0, 40)}...` : path}
                  size="small"
                  color="info"
                  variant="soft"
                />
              </Tooltip>
            ))}
          </Box>
        </Box>

        <Divider sx={{borderStyle: 'dashed'}} />

        {/* Meta Campaigns */}
        <Box>
          <Box sx={{display: 'flex', alignItems: 'center', gap: 1, mb: 1}}>
            <Iconify icon="solar:tag-horizontal-bold-duotone" width={20} />
            <Typography variant="subtitle2">Meta Campaigns</Typography>
            <Label variant="soft" color="default">
              {event.campaigns.length}
            </Label>
          </Box>
          <Box sx={{display: 'flex', flexWrap: 'wrap', gap: 0.5}}>
            {event.campaigns.map((campaign) => (
              <Tooltip key={campaign} title={campaign.length > 40 ? campaign : ''} arrow>
                <Chip
                  label={campaign.length > 40 ? `${campaign.substring(0, 40)}...` : campaign}
                  size="small"
                  color="success"
                  variant="soft"
                />
              </Tooltip>
            ))}
          </Box>
        </Box>
      </Stack>
    </Card>
  );
}
