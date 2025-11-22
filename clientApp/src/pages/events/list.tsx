import {CONFIG} from "../../global-config";
import EventsListView from "../../sections/events/view/events-list-view";

const metadata = {title: `Shows List - ${CONFIG.appName}`}

export default function Page() {
  return (
    <>
      <title>{metadata.title}</title>
      <EventsListView/>
    </>
  );
}
