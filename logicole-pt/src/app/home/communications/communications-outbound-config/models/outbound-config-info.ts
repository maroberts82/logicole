import {OutboundConfigSettings} from './outbound-config-settings';
import {OutboundConfigRange} from './outbound-config-range';

export class OutboundConfigInfo {
  public currentSettings: OutboundConfigSettings;
  public httpRetriesRange: OutboundConfigRange;
  public timeoutRange: OutboundConfigRange;
  public maxTransferTimeRange: OutboundConfigRange;
  public readTimeoutTimeRange: OutboundConfigRange;
  public writeTimeoutTimeRange: OutboundConfigRange;
  public cachedDmlssAuthTokenExpirationOffsetRange: OutboundConfigRange;
  public ssoSapTewlsHttpRetriesRange: OutboundConfigRange;
}
