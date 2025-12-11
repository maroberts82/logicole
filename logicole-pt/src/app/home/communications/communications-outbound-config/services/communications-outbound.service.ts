import {Injectable} from '@angular/core';
import {OutboundConfigInfo} from '../models/outbound-config-info';

@Injectable()
export class CommunicationsOutboundService {
  constructor() {
  }

  public static getOutboundConfigInfo(): OutboundConfigInfo {
    return {
      currentSettings: {
        httpRetries: 3,
        connectionTimeoutSeconds: 30,
        callMaximumTimeoutSeconds: 30,
        readTimeoutSeconds: 0,
        writeTimeoutSeconds: 0,
        maximoUrl: '',
        maximoEnabled: true,
        cachedDmlssAuthTokenExpirationOffset: 300,
        externalCommsInd: true,
        useCachedAuthTokens: true,
        daasProperties: {
          interfaceEnabled: true,
          primaryIp: '000.000.000.000',
          secondaryIp: '000.000.000.000',
          urlPattern: 'https://<ip>/msg_data/certsubmit?channel=<account>',
          x12TestIndicator: true
        },
        ssoSapTewlsHttpRetries: 3,
        ssoSapTewlsUrl: ''
      },
      httpRetriesRange: {
        maxValue: 60,
        minValue: 0,
      },
      timeoutRange: {
        maxValue: 3600,
        minValue: 0,
      },
      maxTransferTimeRange: {
        maxValue: 3600,
        minValue: 0,
      },
      readTimeoutTimeRange: {
        maxValue: 3600,
        minValue: 0,
      },
      writeTimeoutTimeRange: {
        maxValue: 3600,
        minValue: 0
      },
      cachedDmlssAuthTokenExpirationOffsetRange: {
        maxValue: 3600,
        minValue: 300,
      },
      ssoSapTewlsHttpRetriesRange: {
        maxValue: 60,
        minValue: 0
      }
    };
  }
}
