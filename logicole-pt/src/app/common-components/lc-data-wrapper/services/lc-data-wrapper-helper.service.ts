import {Injectable} from '@angular/core';
import {LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';

@Injectable({
  providedIn: 'root'
})
export class LcDataWrapperHelperService {

  constructor() {
  }

  public addHeaderButton(lcDataWrapperSettings: LcDataWrapperSettings, lcHeaderButton: LcHeaderButton): void {
    if (!lcDataWrapperSettings.headerButtons) {
      lcDataWrapperSettings.headerButtons = [];
    }

    const index: number = lcDataWrapperSettings.headerButtons.indexOf(lcHeaderButton);
    if (index === -1) {
      lcDataWrapperSettings.headerButtons.push(lcHeaderButton);
    }
  }

  public removeHeaderButton(lcDataWrapperSettings: LcDataWrapperSettings, lcHeaderButton: LcHeaderButton): void {
    const headerButtons = lcDataWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }
}
