import type {Event} from './types';

import Box from '@mui/material/Box';
import Tooltip from '@mui/material/Tooltip';
import IconButton from '@mui/material/IconButton';

import {paths} from 'src/routes/paths';
import {RouterLink} from 'src/routes/components';

import {Iconify} from 'src/components/iconify';

// ----------------------------------------------------------------------

type Props = {
  event?: Event;
};

export function EventToolbar({event}: Props) {
  const handlePrint = () => {
    window.print();
  };

  const handleShare = () => {
    if (navigator.share) {
      navigator
        .share({
          title: event?.name,
          text: event?.description,
          url: window.location.href,
        })
        .catch((error) => console.log('Error sharing', error));
    }
  };

  return (
    <Box
      sx={{
        gap: 3,
        display: 'flex',
        mb: {xs: 3, md: 5},
        flexDirection: {xs: 'column', sm: 'row'},
        alignItems: {xs: 'flex-end', sm: 'center'},
      }}
    >
      <Box
        sx={{
          gap: 1,
          width: 1,
          flexGrow: 1,
          display: 'flex',
        }}
      >
        <Tooltip title="Edit">
          <IconButton component={RouterLink} href={paths.dashboard.events.edit(event?.id || '')}>
            <Iconify icon="solar:pen-bold" />
          </IconButton>
        </Tooltip>

        <Tooltip title="View">
          <IconButton component={RouterLink} href={paths.dashboard.events.details(event?.id || '')}>
            <Iconify icon="solar:eye-bold" />
          </IconButton>
        </Tooltip>

        <Tooltip title="Download">
          <IconButton>
            <Iconify icon="eva:cloud-download-fill" />
          </IconButton>
        </Tooltip>

        <Tooltip title="Print">
          <IconButton onClick={handlePrint}>
            <Iconify icon="solar:printer-minimalistic-bold" />
          </IconButton>
        </Tooltip>

        <Tooltip title="Send">
          <IconButton>
            <Iconify icon="custom:send-fill" />
          </IconButton>
        </Tooltip>

        <Tooltip title="Share">
          <IconButton onClick={handleShare}>
            <Iconify icon="solar:share-bold" />
          </IconButton>
        </Tooltip>
      </Box>
    </Box>
  );
}
