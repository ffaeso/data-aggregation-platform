import {paths} from 'src/routes/paths';

import {DashboardContent} from 'src/layouts/dashboard';

import {CustomBreadcrumbs} from 'src/components/custom-breadcrumbs';

import {EventsCreateEditForm} from '../events-create-edit-form';

// ----------------------------------------------------------------------

export function EventsCreateView() {
  return (
    <DashboardContent maxWidth="xl">
      <CustomBreadcrumbs
        heading="Create a new event"
        links={[
          { name: 'Dashboard', href: paths.dashboard.root },
          { name: 'Events', href: paths.dashboard.events.list },
          { name: 'Create' },
        ]}
        sx={{ mb: { xs: 3, md: 5 } }}
      />

      <EventsCreateEditForm />
    </DashboardContent>
  );
}
