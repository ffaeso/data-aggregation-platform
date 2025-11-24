import type {IDatePickerControl} from 'src/types/common';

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

// Google Analytics Metric
export type GoogleAnalyticsMetric = {
  id: number;
  newUsers: number;
  totalUsers: number;
  pagePath: string;
  metricDate: string;
};

// Meta (Facebook) Metric
export type MetaMetric = {
  id: number;
  campaignName: string;
  metricDate: string;
  spend: number;
  addToCart: number;
};

// Unified Metric for display (combines GA and Meta)
export type UnifiedMetric = {
  id: string;
  source: 'ga' | 'meta';
  name: string; // pagePath or campaignName
  date: string;
  newUsers?: number;
  totalUsers?: number;
  spend?: number;
  addToCart?: number;
};

// Filters for metrics table
export type EventMetricTableFilters = {
  name: string;
  source: 'all' | 'ga' | 'meta';
  startDate: IDatePickerControl;
  endDate: IDatePickerControl;
};
