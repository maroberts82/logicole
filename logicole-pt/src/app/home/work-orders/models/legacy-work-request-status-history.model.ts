export class LegacyWorkRequestStatusHistory {
  public statusName: string;
  public engineeringStatus: string;
  public changedBy: string;
  public userChangedDate: string;
  public systemChangedDate: string;
  public userChangedDateUTC: Date;
  public systemChangedDateUTC: Date;
  public calendarDays: string;
  public businessDays: string;
  public statusHistorySerial: number;
  public isCurrentStatus: boolean;
  //PT only
  public calendarDaysFormatted: string;
}
