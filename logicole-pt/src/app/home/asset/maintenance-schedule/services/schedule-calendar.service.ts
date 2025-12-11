import {Injectable, OnDestroy} from '@angular/core';
import {Subject} from 'rxjs';
import {Calendar} from '../models/calendar.model';

@Injectable()
export class ScheduleCalendarService implements OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  private update$: Subject<Calendar> = new Subject<Calendar>();
  public readonly YEAR_VIEW = 'year';
  public readonly MONTH_VIEW = 'month';
  public readonly WEEK_VIEW = 'week';
  public readonly ONE_DAY = 24 * 60 * 60 * 1000;
  public readonly months = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'June', 'July', 'Aug', 'Sept', 'Oct', 'Nov', 'Dec'];
  public readonly days = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];

  constructor() {
  }

  public updateCalendar(calendar: Calendar): void {
    this.update$.next(calendar);
  }

  public updateCalendarToMonth(calendar: Calendar, date: Date): void {
    calendar.startDate = date;
    calendar.view = 'month';
    this.update$.next(calendar);
  }

  public updateCalendarToWeek(calendar: Calendar, date: Date): void {
    calendar.startDate = date;
    calendar.view = 'week';
    this.update$.next(calendar);
  }

  public onUpdate(): Subject<Calendar> {
    return this.update$;
  }

  public addDays(date: Date, days: number): Date {
    const timeForDay = this.ONE_DAY;
    const time = date.getTime() + days * timeForDay;
    return new Date(time);
  }

  public getDaysInMonth(date: Date): number {
    return new Date(date.getFullYear(), date.getMonth() + 1, 0).getDate();
  }

  public findFirstDayOfTheWeek(day: Date): Date {
    const firstDayOfTheWeek = new Date(day.getTime());
    firstDayOfTheWeek.setDate(day.getDate() - day.getDay());
    return firstDayOfTheWeek;
  }

  public findFirstDayInTheMonth(day: Date): Date {
    return new Date(day.getFullYear(), day.getMonth(), 1);
  }

  public findLastDayOfTheWeek(firstDay: Date): Date {
    return this.addDays(firstDay, 6);
  }

  public isOnCalendar(calendar: Calendar, date: Date): number {
    const actualDate: Date = new Date(date);
    if (calendar.view === this.YEAR_VIEW) {
      return this.isInYear(calendar, actualDate);
    } else if (calendar.view === this.MONTH_VIEW) {
      return this.isInMonth(calendar, actualDate);
    } else {
      return this.isDay(calendar, actualDate);
    }
  }

  private isInYear(calendar: Calendar, date: Date): number {
    if (calendar.startDate.getFullYear() === date.getFullYear()) {
      return date.getMonth();
    }
  }

  private isInMonth(calendar: Calendar, date: Date): number {
    for (let i = 0; i < calendar.weeksToDisplay.length; i++) {
      const currentWeek = calendar.weeksToDisplay[i];
      const weekStartDate = currentWeek[0];
      const weekEndDate = currentWeek[1];

      if (date.getTime() >= weekStartDate.getTime()
        && date.getTime() <= weekEndDate.getTime()) {
        return i;
      }
    }
  }

  public isDay(calendar: Calendar, date: Date): number {
    date.setHours(0, 0, 0, 0);

    for (let currentDate = calendar.startDate; currentDate <= calendar.endDate;) {
      if (currentDate.toDateString() === date.toDateString()) {
        return date.getDay();
      }

      currentDate = new Date(currentDate.getTime() + 24 * 60 * 60 * 1000);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
