import { ColumnDefs } from './column-defs.model';

export class RefData {
  public id: any;
  public isEditable: boolean;
  public collectionName: string;
  public description: string ;
  public module: string;
  public columnDefs: Array<ColumnDefs> = [];
}
