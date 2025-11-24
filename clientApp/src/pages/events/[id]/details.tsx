import type {Event} from 'src/sections/events/types';

import useSWR from 'swr';

import {useParams} from 'src/routes/hooks';

import {CONFIG} from 'src/global-config';
import {fetcher, endpoints} from 'src/lib/axios';

import {LoadingScreen} from 'src/components/loading-screen';

import {EventDetailsView} from 'src/sections/events/view';

// ----------------------------------------------------------------------

const metadata = {title: `Event details | Dashboard - ${CONFIG.appName}`};

export default function Page() {
  const {id = ''} = useParams();

  const {data: event, isLoading, error} = useSWR<Event>(
    id ? endpoints.events.details(id) : null,
    fetcher
  );

  if (isLoading) {
    return <LoadingScreen />;
  }

  if (error || !event) {
    return <div>Error loading event</div>;
  }

  return (
    <>
      <title>{metadata.title}</title>

      <EventDetailsView event={event} />
    </>
  );
}
