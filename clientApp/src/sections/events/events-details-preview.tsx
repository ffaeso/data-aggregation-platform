import Box from '@mui/material/Box';
import Chip from '@mui/material/Chip';
import Button from '@mui/material/Button';
import Dialog from '@mui/material/Dialog';
import Divider from '@mui/material/Divider';
import Container from '@mui/material/Container';
import Typography from '@mui/material/Typography';
import DialogActions from '@mui/material/DialogActions';

import {Scrollbar} from 'src/components/scrollbar';
import {EmptyContent} from 'src/components/empty-content';

// ----------------------------------------------------------------------

type Props = {
  name: string;
  open: boolean;
  description?: string;
  isValid: boolean;
  onClose: () => void;
  onSubmit: () => void;
  isSubmitting: boolean;
  pagePaths: string[];
  campaigns: string[];
};

export function EventsDetailsPreview({
  open,
  name,
  description,
  pagePaths,
  campaigns,
  isValid,
  onClose,
  onSubmit,
  isSubmitting,
}: Props) {
  const hasContent = name || description || pagePaths.length > 0 || campaigns.length > 0;

  return (
    <Dialog fullScreen open={open} aria-hidden={!open} onClose={onClose}>
      <DialogActions sx={{ py: 2, px: 3 }}>
        <Typography variant="h6" sx={{ flexGrow: 1 }}>
          Preview
        </Typography>

        <Button variant="outlined" color="inherit" onClick={onClose}>
          Cancel
        </Button>

        <Button
          type="submit"
          variant="contained"
          disabled={!isValid}
          loading={isSubmitting}
          onClick={onSubmit}
        >
          Create
        </Button>
      </DialogActions>

      <Divider />

      {hasContent ? (
        <Scrollbar>
          <Container sx={{ my: 10 }}>
            <Box sx={{ mx: 'auto', maxWidth: 720 }}>
              <Typography variant="h3" sx={{ mb: 2 }}>
                {name}
              </Typography>

              {description && (
                <Typography variant="body1" sx={{ mb: 4, color: 'text.secondary' }}>
                  {description}
                </Typography>
              )}

              {pagePaths.length > 0 && (
                <Box sx={{ mb: 3 }}>
                  <Typography variant="subtitle2" sx={{ mb: 1.5 }}>
                    Page Paths
                  </Typography>
                  <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 1 }}>
                    {pagePaths.map((path) => (
                      <Chip key={path} label={path} size="medium" color="info" variant="soft" />
                    ))}
                  </Box>
                </Box>
              )}

              {campaigns.length > 0 && (
                <Box>
                  <Typography variant="subtitle2" sx={{ mb: 1.5 }}>
                    Campaigns
                  </Typography>
                  <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 1 }}>
                    {campaigns.map((campaign) => (
                      <Chip
                        key={campaign}
                        label={campaign}
                        size="medium"
                        color="success"
                        variant="soft"
                      />
                    ))}
                  </Box>
                </Box>
              )}
            </Box>
          </Container>
        </Scrollbar>
      ) : (
        <EmptyContent filled title="Empty content!" />
      )}
    </Dialog>
  );
}
