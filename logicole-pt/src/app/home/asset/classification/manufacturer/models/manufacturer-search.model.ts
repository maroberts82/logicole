'use strict';

import {OrganizationRef} from '@lc-app-models';

export class ManufacturerSearch {
  public detailsFound: boolean = false;
  public detailsRetrieved: boolean = false;
  public isActive: boolean = false;

  public id: string;
  public isActiveFormatted: string = '';
  public manufacturerCode: string = '';
  public manufacturerName: string = '';
  public updatedBy:  string = '';

  public updatedDateTime: Date = new Date();

  public managedByNodeRef: OrganizationRef;

  // PT Only:
  public selected: boolean = false;
  public updatedDateTimeFormatForCsv: string = '';

  // constructor(obj: ManufacturerSearch);
  constructor(obj?: any) {}

}
