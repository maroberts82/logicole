import {LcColumnDefinition} from './lc-column-definition';

export interface LcExportSettings {
  columns?: LcColumnDefinition[];
  generateHeaders?: boolean;
  fileName?: string;
  exportAsExcelCsv?: boolean;
  forOfficialUseOnlyHeader?: boolean;
  extraRows?: any[];
  filterRowsWithNullValue?: boolean;
  jsonDotNotationPathToNonNullFieldToFilter?: string;
  exportButtonTooltipExtension?: string;
}
