import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'categoryFilterPipe'
})
export class CategoryFilterPipe implements PipeTransform {

  public transform(categories: any[], searchList: string[]): any[] {
    if (!categories || categories.length === 0) {
      return [];
    }
    if (!searchList || searchList.length === 0) {
      return categories;
    }
    return categories.filter(category => {
      let found = false;
      if (searchList) {
        found = true;
        if (searchList.indexOf(category.commodityCodeRef.code) > -1) {
          found = false;
        }
      }
      return (found);
    });
  }

}
