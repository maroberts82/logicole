import {Pipe, PipeTransform} from '@angular/core';

@Pipe({
  name: 'serviceFilterPipe'
})
export class ServiceFilterPipe implements PipeTransform {

  public transform(services: any[], searchValue: string): any[] {
    if (!services || services.length === 0) {
      return [];
    }
    if (!searchValue || searchValue.length === 0) {
      return services;
    }
    return services.filter(service => {
      if (searchValue) {
        if (service.toLowerCase().indexOf(searchValue.toLowerCase()) > -1) {
          return true;
        }
      }
      return false;
    });
  }
}
