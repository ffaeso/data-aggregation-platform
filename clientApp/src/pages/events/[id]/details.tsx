import type {Event} from 'src/sections/events/types';

import useSWR from 'swr';

import Button from '@mui/material/Button';

import {paths} from 'src/routes/paths';
import {useParams} from 'src/routes/hooks';
import {RouterLink} from 'src/routes/components';

import {CONFIG} from 'src/global-config';
import {fetcher, endpoints} from 'src/lib/axios';
import {DashboardContent} from 'src/layouts/dashboard';

import {Iconify} from 'src/components/iconify';
import {EmptyContent} from 'src/components/empty-content';

import {EventDetailsView} from 'src/sections/events/view';
import {EventDetailsSkeleton} from 'src/sections/events/event-skeleton';

// ----------------------------------------------------------------------

const metadata = {title: `Event details | Dashboard - ${CONFIG.appName}`};

export default function Page() {
  const {id = ''} = useParams();

  const {data: event, isLoading, error} = useSWR<Event>(
    id ? endpoints.events.details(id) : null,
    fetcher
  );

  if (isLoading) {
    return (
      <>
        <title>{metadata.title}</title>

        <DashboardContent>
          <EventDetailsSkeleton />
        </DashboardContent>
      </>
    );
  }

  if (error || !event) {
    return (
      <>
        <title>{metadata.title}</title>

        <DashboardContent sx={{pt: 5}}>
          <EmptyContent
            filled
            title="Event not found!"
            action={
              <Button
                component={RouterLink}
                href={paths.dashboard.events.list}
                startIcon={<Iconify width={16} icon="eva:arrow-ios-back-fill" />}
                sx={{mt: 3}}
              >
                Back to list
              </Button>
            }
            sx={{py: 10, height: 'auto', flexGrow: 'unset'}}
          />
        </DashboardContent>
      </>
    );
  }

  return (
    <>
      <title>{metadata.title}</title>

      <EventDetailsView event={event} />
    </>
  );
}
