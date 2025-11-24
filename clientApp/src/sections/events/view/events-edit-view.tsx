import type {EventFormData} from '../types';

import {paths} from 'src/routes/paths';

import {DashboardContent} from 'src/layouts/dashboard';

import {CustomBreadcrumbs} from 'src/components/custom-breadcrumbs';

import {EventsCreateEditForm} from '../events-create-edit-form';

// ----------------------------------------------------------------------

type Props = {
  event?: EventFormData;
};

export function EventsEditView({event}: Props) {
  const truncatedName = event?.name
    ? event.name.length > 50
      ? `${event.name.substring(0, 50)}...`
      : event.name
    : 'Edit';

  return (
    <DashboardContent maxWidth="xl">
      <CustomBreadcrumbs
        heading="Edit event"
        links={[
          {name: 'Dashboard', href: paths.dashboard.root},
          {name: 'Events', href: paths.dashboard.events.list},
          {name: truncatedName},
        ]}
        sx={{mb: {xs: 3, md: 5}}}
      />

      <EventsCreateEditForm currentEvent={event} />
    </DashboardContent>
  );
}
