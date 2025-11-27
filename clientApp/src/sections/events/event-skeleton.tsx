import Box from '@mui/material/Box';
import Card from '@mui/material/Card';
import Stack from '@mui/material/Stack';
import Divider from '@mui/material/Divider';
import Skeleton from '@mui/material/Skeleton';

// ----------------------------------------------------------------------

export function EventDetailsSkeleton() {
  return (
    <Box>
      {/* Breadcrumbs skeleton */}
      <Stack spacing={1} sx={{mb: {xs: 3, md: 5}}}>
        <Skeleton sx={{height: 16, width: 200}} />
        <Skeleton sx={{height: 32, width: 300}} />
      </Stack>

      {/* Toolbar skeleton */}
      <Box
        sx={{
          gap: 1,
          display: 'flex',
          mb: {xs: 3, md: 5},
        }}
      >
        {Array.from({length: 6}, (_, index) => (
          <Skeleton key={index} variant="circular" sx={{width: 40, height: 40}} />
        ))}
      </Box>

      {/* Event info card skeleton */}
      <Card sx={{p: 3, mb: {xs: 3, md: 5}}}>
        <Stack spacing={3}>
          <Box>
            <Skeleton sx={{height: 24, width: '60%', mb: 1}} />
            <Skeleton sx={{height: 16, width: '80%'}} />
          </Box>

          <Divider sx={{borderStyle: 'dashed'}} />

          <Box sx={{display: 'flex', gap: 4, flexWrap: 'wrap'}}>
            <Box sx={{minWidth: 200}}>
              <Skeleton sx={{height: 20, width: 150, mb: 1}} />
              <Skeleton sx={{height: 16, width: 200}} />
            </Box>
            <Box sx={{flexGrow: 1}}>
              <Skeleton sx={{height: 20, width: 100, mb: 1}} />
              <Box sx={{display: 'flex', gap: 0.5}}>
                <Skeleton sx={{height: 24, width: 80}} />
                <Skeleton sx={{height: 24, width: 80}} />
                <Skeleton sx={{height: 24, width: 80}} />
              </Box>
            </Box>
          </Box>

          <Divider sx={{borderStyle: 'dashed'}} />

          <Box>
            <Skeleton sx={{height: 20, width: 150, mb: 1}} />
            <Box sx={{display: 'flex', gap: 0.5}}>
              <Skeleton sx={{height: 24, width: 120}} />
              <Skeleton sx={{height: 24, width: 120}} />
            </Box>
          </Box>

          <Divider sx={{borderStyle: 'dashed'}} />

          <Box>
            <Skeleton sx={{height: 20, width: 150, mb: 1}} />
            <Box sx={{display: 'flex', gap: 0.5}}>
              <Skeleton sx={{height: 24, width: 150}} />
              <Skeleton sx={{height: 24, width: 150}} />
            </Box>
          </Box>
        </Stack>
      </Card>

      {/* Analytics cards skeleton */}
      <Card sx={{mb: {xs: 3, md: 5}}}>
        <Stack
          divider={<Divider orientation="vertical" flexItem sx={{borderStyle: 'dashed'}} />}
          sx={{py: 2, flexDirection: 'row'}}
        >
          {Array.from({length: 4}, (_, index) => (
            <Box
              key={index}
              sx={{
                px: 3,
                width: 1,
                display: 'flex',
                alignItems: 'center',
                gap: 2,
              }}
            >
              <Skeleton variant="circular" sx={{width: 48, height: 48}} />
              <Box sx={{flexGrow: 1}}>
                <Skeleton sx={{height: 16, width: '60%', mb: 0.5}} />
                <Skeleton sx={{height: 24, width: '40%'}} />
              </Box>
            </Box>
          ))}
        </Stack>
      </Card>

      {/* Table skeleton */}
      <Card>
        {/* Tabs skeleton */}
        <Box sx={{px: 2.5, pt: 2}}>
          <Box sx={{display: 'flex', gap: 2}}>
            <Skeleton sx={{height: 40, width: 100}} />
            <Skeleton sx={{height: 40, width: 150}} />
            <Skeleton sx={{height: 40, width: 120}} />
          </Box>
        </Box>

        {/* Filters skeleton */}
        <Box sx={{p: 2.5, display: 'flex', gap: 2}}>
          <Skeleton sx={{height: 56, width: 180}} />
          <Skeleton sx={{height: 56, width: 180}} />
          <Skeleton sx={{height: 56, flexGrow: 1}} />
        </Box>

        {/* Table rows skeleton */}
        <Box sx={{px: 2}}>
          {Array.from({length: 5}, (_, index) => (
            <Box key={index} sx={{py: 2, borderBottom: 1, borderColor: 'divider'}}>
              <Box sx={{display: 'flex', gap: 2, alignItems: 'center'}}>
                <Skeleton sx={{height: 20, width: 100}} />
                <Skeleton sx={{height: 24, width: 60}} />
                <Skeleton sx={{height: 20, flexGrow: 1}} />
                <Skeleton sx={{height: 20, width: 80}} />
                <Skeleton sx={{height: 20, width: 80}} />
                <Skeleton sx={{height: 20, width: 80}} />
                <Skeleton sx={{height: 20, width: 80}} />
              </Box>
            </Box>
          ))}
        </Box>
      </Card>
    </Box>
  );
}
