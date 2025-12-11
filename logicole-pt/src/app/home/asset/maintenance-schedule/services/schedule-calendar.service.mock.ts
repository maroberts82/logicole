import {Subject} from 'rxjs';
import {Calendar} from '../models/calendar.model';

export class ScheduleCalendarServiceMock {
  public readonly YEAR_VIEW = 'year';
  public readonly MONTH_VIEW = 'month';
  public readonly WEEK_VIEW = 'week';
  public readonly ONE_DAY = 24 * 60 * 60 * 1000;
  public readonly months = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'June', 'July', 'Aug', 'Sept', 'Oct', 'Nov', 'Dec'];
  public readonly days = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];

  constructor() {

  }

  public updateCalendar(calendar: Calendar): void {

  }

  public updateCalendarToMonth(calendar: Calendar, date: Date): void {

  }

  public updateCalendarToWeek(calendar: Calendar, date: Date): void {

  }

  public onUpdate(): Subject<Calendar> {
    return new Subject<Calendar>();
  }

  public addDays(date: Date, days: number): Date {
    return new Date();
  }

  public getDaysInMonth(date: Date): number {
    return 0;
  }

  public findFirstDayOfTheWeek(day: Date): Date {
    return new Date();
  }

  public findFirstDayInTheMonth(day: Date): Date {
    return new Date();
  }

  public findLastDayOfTheWeek(firstDay: Date): Date {
    return new Date();
  }

  public isOnCalendar(calendar: Calendar, date: Date): number {
    return 0;
  }
}
