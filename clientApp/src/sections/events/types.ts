// ----------------------------------------------------------------------

// Event from API (with required id)
export type Event = {
  id: string;
  name: string;
  description: string;
  campaignStartDate: string;
  campaignEndDate: string;
  eventDates?: string[];
  pagePaths: string[];
  campaigns: string[];
  createdAt: string;
  createdBy: string;
  updatedAt: string;
  updatedBy: string;
};

// Event for form (id is optional for new events)
export type EventFormData = {
  id?: string;
  name: string;
  description: string;
  campaignStartDate: string;
  campaignEndDate: string;
  eventDates?: string[];
  pagePaths: string[];
  campaigns: string[];
  createdAt?: string;
  createdBy?: string;
  updatedAt?: string;
  updatedBy?: string;
};
