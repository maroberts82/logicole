import {LcFilterSettings} from './lc-filter-settings';
import {LcSortSettings} from './lc-sort-settings';
import {LcHeaderButton} from './lc-header-button';
import {LcContentSettings} from './lc-content-settings';
import {LcExportSettings} from './lc-export-settings';
import {LcPaginationSettings} from './lc-pagination-settings';
import {LcInputSelectorSettings} from './lc-input-selector-settings';
import {LcButtonGroupSettings} from './lc-button-group-settings';
import {DataField} from './data-field';

export interface LcDataWrapperSettings {
  id: string;
  title?: string;
  titleIcon?: string;
  titleTextSize?: string;
  totalCountLabel?: string;
  dataFields?: DataField[];
  filterSettings?: LcFilterSettings;
  sortSettings?: LcSortSettings;
  headerButtons?: LcHeaderButton[];
  contentSettings?: LcContentSettings;
  exportSettings?: LcExportSettings;
  paginationSettings?: LcPaginationSettings;
  inputSelectorSettings?: LcInputSelectorSettings;
  buttonGroupSettings?: LcButtonGroupSettings;
  buttonClasses?: string;
  showRefresh?: boolean;
  showExport?: boolean;
  showDisableActions?: boolean;
  showButtonGroup?: boolean;
  showSelectInput?: boolean;
  showHeading?: boolean;
  isInnerObject?: boolean;
  isCollapsible?: boolean;
  isCollapsed?: boolean;
}
