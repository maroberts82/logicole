import {Pipe, PipeTransform} from '@angular/core';

@Pipe({
  name: 'userFilterPipe'
})
export class UserFilterPipe implements PipeTransform {

  public transform(users: any[], userTxtFilter: string, userRadioFilter: string): any[] {
    if (!users || users.length === 0) {
      return [];
    }
    if ((!userTxtFilter || userTxtFilter.length === 0) &&
      (!userRadioFilter || userRadioFilter.length === 0 || userRadioFilter === 'All')) {
      return users;
    }
    return users.filter(user => {
      // TODO: Think of a better way to do this
      if (userTxtFilter) {
        const slepRole: string = user.slepRole ? user.slepRole.toLowerCase() : '';
        const service: string = user.service ? user.service.toLowerCase() : '';
        const firstName: string = user.firstName ? user.firstName.toLowerCase() : '';
        const lastName: string = user.lastName ? user.lastName.toLowerCase() : '';

        if ((slepRole + (Boolean(service) ? (' (' + service + ')') : '') + ' - ' + lastName + ', ' + firstName).indexOf((userTxtFilter.toLowerCase())) > -1) {
          // Do nothing
        } else {
          return false;
        }
      }

      if (userRadioFilter) {
        if (userRadioFilter === 'All' ||
          (userRadioFilter === 'Existing' && user.updater.indexOf(' By') === 0) ||
          (userRadioFilter === 'New' && user.updater.indexOf(' By') !== 0)) {
          // Do nothing
        } else {
          return false;
        }
      }

      return true;
    });
  }
}
