import {LcTooltipSettings} from './lc-tooltip-settings';

export interface LcHeaderButton {
  text: string;
  actionId: string;
  icon?: string;
  isDisabled?: boolean;
  tooltipSettings?: LcTooltipSettings;
  callback?: Function;
}
