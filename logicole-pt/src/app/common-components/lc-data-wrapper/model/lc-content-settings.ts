import {LcContentView} from './lc-content-view';

export interface LcContentSettings {
  contentViews: LcContentView[];
  defaultViewId: string;
  ariaLabel?: string;
  currentSelectionInAriaLabel?: boolean;
}
