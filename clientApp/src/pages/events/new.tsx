import {CONFIG} from 'src/global-config';

import {EventsCreateView} from 'src/sections/events/view';

// ----------------------------------------------------------------------

const metadata = { title: `Create a new show | Dashboard - ${CONFIG.appName}` };

export default function Page() {
  return (
    <>
      <title>{metadata.title}</title>

      <EventsCreateView />
    </>
  );
}
