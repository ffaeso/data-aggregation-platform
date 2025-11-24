import type {UnifiedMetric} from './types';

import Box from '@mui/material/Box';
import Chip from '@mui/material/Chip';
import Tooltip from '@mui/material/Tooltip';
import TableRow from '@mui/material/TableRow';
import TableCell from '@mui/material/TableCell';
import Typography from '@mui/material/Typography';

import {fDate} from 'src/utils/format-time';
import {fCurrency} from 'src/utils/format-number';

// ----------------------------------------------------------------------

type Props = {
  row: UnifiedMetric;
};

export function EventMetricTableRow({row}: Props) {
  return (
    <TableRow hover>
      <TableCell sx={{whiteSpace: 'nowrap'}}>{fDate(row.date)}</TableCell>

      <TableCell>
        <Chip
          label={row.source === 'ga' ? 'GA' : 'Meta'}
          size="small"
          color={row.source === 'ga' ? 'info' : 'success'}
          variant="soft"
        />
      </TableCell>

      <TableCell>
        <Tooltip title={row.name.length > 50 ? row.name : ''} arrow>
          <Box sx={{maxWidth: 400}}>
            <Typography variant="body2" noWrap>
              {row.name}
            </Typography>
          </Box>
        </Tooltip>
      </TableCell>

      <TableCell align="right">
        {row.newUsers !== undefined ? row.newUsers.toLocaleString() : '—'}
      </TableCell>

      <TableCell align="right">
        {row.totalUsers !== undefined ? row.totalUsers.toLocaleString() : '—'}
      </TableCell>

      <TableCell align="right">{row.spend !== undefined ? fCurrency(row.spend) : '—'}</TableCell>

      <TableCell align="right">
        {row.addToCart !== undefined ? row.addToCart.toLocaleString() : '—'}
      </TableCell>
    </TableRow>
  );
}
