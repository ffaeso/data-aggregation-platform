import {useBoolean, usePopover} from 'minimal-shared/hooks';

import Box from '@mui/material/Box';
import Chip from '@mui/material/Chip';
import Button from '@mui/material/Button';
import MenuList from '@mui/material/MenuList';
import MenuItem from '@mui/material/MenuItem';
import TableRow from '@mui/material/TableRow';
import Checkbox from '@mui/material/Checkbox';
import TableCell from '@mui/material/TableCell';
import IconButton from '@mui/material/IconButton';

import {paths} from 'src/routes/paths';
import {RouterLink} from 'src/routes/components';

import {Iconify} from 'src/components/iconify';
import {ConfirmDialog} from 'src/components/custom-dialog';
import {CustomPopover} from 'src/components/custom-popover';

// ----------------------------------------------------------------------

type Show = {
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
  row: Show;
  selected: boolean;
  onSelectRow: () => void;
  onDeleteRow: () => void;
};

export function EventsTableRow({ row, selected, onSelectRow, onDeleteRow }: Props) {
  const confirmDialog = useBoolean();
  const menuActions = usePopover();

  const detailsHref = `${paths.dashboard.events.list}/${row.id}`;
  const editHref = `${paths.dashboard.events.list}/${row.id}/edit`;

  return (
    <>
      <TableRow hover selected={selected}>
        <TableCell padding="checkbox">
          <Checkbox
            checked={selected}
            onClick={onSelectRow}
            slotProps={{
              input: {
                id: `${row.id}-checkbox`,
                'aria-label': `${row.id} checkbox`,
              },
            }}
          />
        </TableCell>

        <TableCell>
          <Box
            sx={{
              maxWidth: 250,
              overflow: 'hidden',
              textOverflow: 'ellipsis',
              whiteSpace: 'nowrap',
            }}
          >
            {row.name}
          </Box>
        </TableCell>

        <TableCell>
          {row.description ? (
            <Box
              sx={{
                maxWidth: 400,
                overflow: 'hidden',
                textOverflow: 'ellipsis',
                whiteSpace: 'nowrap',
              }}
            >
              {row.description}
            </Box>
          ) : (
            <Box component="span" sx={{ color: 'text.disabled', fontSize: '0.875rem' }}>
              —
            </Box>
          )}
        </TableCell>

        <TableCell sx={{ whiteSpace: 'nowrap', fontSize: '0.875rem' }}>
          <Box sx={{ display: 'flex', flexDirection: 'column', gap: 0.5 }}>
            <Box component="span" sx={{ color: 'text.secondary', fontSize: '0.75rem' }}>
              {new Date(row.campaignStartDate).toLocaleDateString()}
            </Box>
            <Box component="span" sx={{ color: 'text.secondary', fontSize: '0.75rem' }}>
              {new Date(row.campaignEndDate).toLocaleDateString()}
            </Box>
          </Box>
        </TableCell>

        <TableCell>
          {row.eventDates && row.eventDates.length > 0 ? (
            <Chip
              label={`${row.eventDates.length} date${row.eventDates.length > 1 ? 's' : ''}`}
              size="small"
              variant="soft"
              sx={{ cursor: 'default' }}
            />
          ) : (
            <Box component="span" sx={{ color: 'text.disabled', fontSize: '0.875rem' }}>
              —
            </Box>
          )}
        </TableCell>

        <TableCell>
          <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 0.5 }}>
            {row.pagePaths.slice(0, 2).map((path) => (
              <Chip
                key={path}
                label={path.length > 32 ? `${path.substring(0, 32)}...` : path}
                size="small"
                color="info"
                variant="soft"
                sx={{ maxWidth: 250 }}
              />
            ))}
            {row.pagePaths.length > 2 && (
              <Chip
                label={`+${row.pagePaths.length - 2} more`}
                size="small"
                variant="soft"
                sx={{ cursor: 'default' }}
              />
            )}
          </Box>
        </TableCell>

        <TableCell>
          <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 0.5 }}>
            {row.campaigns.slice(0, 2).map((campaign) => (
              <Chip
                key={campaign}
                label={campaign.length > 32 ? `${campaign.substring(0, 32)}...` : campaign}
                size="small"
                color="success"
                variant="soft"
                sx={{ maxWidth: 250 }}
              />
            ))}
            {row.campaigns.length > 2 && (
              <Chip
                label={`+${row.campaigns.length - 2} more`}
                size="small"
                variant="soft"
                sx={{ cursor: 'default' }}
              />
            )}
          </Box>
        </TableCell>

        <TableCell align="right" sx={{ px: 1, whiteSpace: 'nowrap' }}>
          <IconButton color={menuActions.open ? 'inherit' : 'default'} onClick={menuActions.onOpen}>
            <Iconify icon="eva:more-vertical-fill" />
          </IconButton>
        </TableCell>
      </TableRow>

      <CustomPopover
        open={menuActions.open}
        anchorEl={menuActions.anchorEl}
        onClose={menuActions.onClose}
        slotProps={{ arrow: { placement: 'right-top' } }}
      >
        <MenuList>
          <li>
            <MenuItem component={RouterLink} href={detailsHref} onClick={() => menuActions.onClose()}>
              <Iconify icon="solar:eye-bold" />
              View
            </MenuItem>
          </li>

          <li>
            <MenuItem component={RouterLink} href={editHref} onClick={() => menuActions.onClose()}>
              <Iconify icon="solar:pen-bold" />
              Edit
            </MenuItem>
          </li>

          <MenuItem
            onClick={() => {
              confirmDialog.onTrue();
              menuActions.onClose();
            }}
            sx={{ color: 'error.main' }}
          >
            <Iconify icon="solar:trash-bin-trash-bold" />
            Delete
          </MenuItem>
        </MenuList>
      </CustomPopover>

      <ConfirmDialog
        open={confirmDialog.value}
        onClose={confirmDialog.onFalse}
        title="Delete"
        content="Are you sure you want to delete this event?"
        action={
          <Button variant="contained" color="error" onClick={onDeleteRow}>
            Delete
          </Button>
        }
      />
    </>
  );
}
