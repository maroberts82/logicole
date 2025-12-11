export class LcExportFileColumn {
  public fieldName: string;
  public header: string;
  public dataType: string; // Only supports 'date' currently, otherwise text is assumed
}
