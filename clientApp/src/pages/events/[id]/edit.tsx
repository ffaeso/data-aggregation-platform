import type {EventFormData} from 'src/sections/events/types';

import useSWR from 'swr';

import {useParams} from 'src/routes/hooks';

import {CONFIG} from 'src/global-config';
import {fetcher, endpoints} from 'src/lib/axios';

import {LoadingScreen} from 'src/components/loading-screen';

import {EventsEditView} from 'src/sections/events/view';

// ----------------------------------------------------------------------

const metadata = {title: `Edit event | Dashboard - ${CONFIG.appName}`};

export default function Page() {
  const {id = ''} = useParams();

  const {data: event, isLoading, error} = useSWR<EventFormData>(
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

      <EventsEditView event={event} />
    </>
  );
}
