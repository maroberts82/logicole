import {Note, OrganizationRef} from '@lc-app-models';

export class ManufacturerContact {
  public id: string;
  public manufacturerId: string;
  public managedByNodeRef: OrganizationRef;
  public contactType: string;
  public firstName: string = '';
  public lastName: string = '';
  public title: string = '';
  public address1: string = '';
  public address2: string = '';
  public city: string = '';
  public state: string = '';
  public zip: string = '';
  public country: string = '';
  public phone: string = '';
  public fax: string = '';
  public email: string = '';
  public notes: Note[] = [];

  // PT only
  public newContact: boolean;
  public markedForDelete: boolean;
}
