import {Component, Input, OnInit} from '@angular/core';
import {Calendar} from '../../models/calendar.model';
import {ScheduleCalendarService} from '../../services/schedule-calendar.service';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-schedule-calendar',
  templateUrl: './schedule-calendar.component.html'
})
export class ScheduleCalendarComponent implements OnInit {

  @Input() public multiple: boolean;
  @Input() public firstDate: Date;
  @Input() public view: string;

  public calendar: Calendar = new Calendar();
  public month: number;
  public year: number;

  constructor(
    public scheduleCalendarService: ScheduleCalendarService,
    private utilService: UtilService) {
    this.scheduleCalendarService.onUpdate().subscribe(calendar => this.updateCalendar(calendar));
  }

  public ngOnInit() {
    this.calendar.view = this.scheduleCalendarService.WEEK_VIEW;
    this.calendar.startDate = new Date();

    if (this.firstDate && this.firstDate > this.calendar.startDate) {
      this.calendar.startDate = this.firstDate;
    }

    this.updateCalendarDates();
  }

  public onNextScheduleRange(): void {
    if (this.calendar.view === this.scheduleCalendarService.YEAR_VIEW) {
      const newYear = this.calendar.startDate.getFullYear() + 1;
      this.calendar.startDate.setFullYear(newYear);
    } else if (this.calendar.view === this.scheduleCalendarService.MONTH_VIEW) {
      const newMonth = this.calendar.startDate.getMonth() + 1;
      this.calendar.startDate.setMonth(newMonth);
    } else {
      this.calendar.startDate = this.scheduleCalendarService.addDays(this.calendar.startDate, 7);
    }

    this.updateCalendarDates();
  }

  public onPreviousScheduleRange(): void {
    if (this.calendar.view === this.scheduleCalendarService.YEAR_VIEW) {
      const newYear = this.calendar.startDate.getFullYear() - 1;
      this.calendar.startDate.setFullYear(newYear);
    } else if (this.calendar.view === this.scheduleCalendarService.MONTH_VIEW) {
      const newMonth = this.calendar.startDate.getMonth() - 1;
      this.calendar.startDate.setMonth(newMonth);
    } else {
      this.calendar.startDate = this.scheduleCalendarService.addDays(this.calendar.startDate, -7);
    }

    this.updateCalendarDates();
  }

  public updateCalendarView(view: string) {
    const newCalendar = new Calendar();
    newCalendar.startDate = this.scheduleCalendarService.findFirstDayOfTheWeek(this.calendar.startDate);
    newCalendar.endDate = this.calendar.endDate;
    newCalendar.view = view;
    this.calendar = newCalendar;
    this.loadDaysToDisplay();
    this.loadWeeksToDisplay();
  }

  private loadDaysToDisplay() {
    this.calendar.daysToDisplay = [];

    for (let i: number = 0; i < 7; i++) {
      this.calendar.daysToDisplay.push(this.scheduleCalendarService.addDays(this.calendar.startDate, i));
    }

  }

  private loadWeeksToDisplay() {
    this.calendar.weeksToDisplay = [];
    const monthStartDay = this.scheduleCalendarService.findFirstDayInTheMonth(this.calendar.startDate);
    const weekStartDay = this.scheduleCalendarService.findFirstDayOfTheWeek(monthStartDay);
    let daysInMonth = this.scheduleCalendarService.getDaysInMonth(this.calendar.startDate);
    daysInMonth += monthStartDay.getDay();
    let week = 0;

    while (daysInMonth > 0) {
      const startOfWeek = this.scheduleCalendarService.addDays(weekStartDay, week * 7);
      const endOfWeek = this.scheduleCalendarService.addDays(weekStartDay, week * 7 + 6);
      this.calendar.weeksToDisplay.push([startOfWeek, endOfWeek]);
      daysInMonth -= 7;
      week++;
    }
  }

  private updateCalendar(calendar: Calendar): void {
    this.calendar = calendar;
    this.updateCalendarDates();
  }

  public updateFirstDate(date: Date) {
    const newFirstDate = date && new Date(date);
    if (newFirstDate && newFirstDate < this.firstDate || !this.firstDate) {
      this.firstDate = newFirstDate;
      this.calendar.startDate = this.firstDate;
      this.updateCalendarDates();
    }
  }

  private updateCalendarDates(): void {
    this.calendar.startDate = this.scheduleCalendarService.findFirstDayOfTheWeek(this.utilService.dateStringCheckAndConvert(this.calendar.startDate));
    this.month = this.calendar.startDate.getMonth();
    this.year = this.calendar.startDate.getFullYear();
    this.calendar.endDate = this.scheduleCalendarService.findLastDayOfTheWeek(this.utilService.dateStringCheckAndConvert(this.calendar.startDate));
    this.loadDaysToDisplay();
    this.loadWeeksToDisplay();
    this.updateCalendarView(this.calendar.view);
  }
}
