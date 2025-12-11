import {Component, Input, OnChanges, OnInit} from '@angular/core';
import {Recurrence} from '../../../models/recurrence/recurrence.model';
import {RecurrenceType} from '../../../models/recurrence/recurrence-type.model';
import {UtilService} from '../../../services/util.service';

@Component({
  selector: 'lc-recurrence-input',
  templateUrl: './lc-recurrence-input.component.html'
})
export class LcRecurrenceInputComponent implements OnInit, OnChanges {

  @Input() public startDate: Date = new Date();
  @Input() public recurrence: Recurrence = new Recurrence();
  @Input() public componentId: string;
  @Input() public isEditable: boolean;
  @Input() public hideLabel: boolean;

  public placeholderDaySelections: boolean[] = new Array<boolean>(7);

  public dayOptions = [
    {value: 'SUNDAY', text: 'Sunday'},
    {value: 'MONDAY', text: 'Monday'},
    {value: 'TUESDAY', text: 'Tuesday'},
    {value: 'WEDNESDAY', text: 'Wednesday'},
    {value: 'THURSDAY', text: 'Thursday'},
    {value: 'FRIDAY', text: 'Friday'},
    {value: 'SATURDAY', text: 'Saturday'},
  ];

  public recurrenceOptions: string[] = [
    'Daily',
    'Weekly',
    'Monthly',
    'Annually',
  ];
  public recurEvery: number = 1;

  constructor(private utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.recurrence && this.recurrence.selectedDaysOfWeek) {
      this.recurrence.selectedDaysOfWeek.forEach((day, index) => {
        this.placeholderDaySelections[this.dayOptions.findIndex(dayOption => dayOption.value === day)] = true;
      });
    }
    this.startDate = new Date(this.startDate);
  }

  public ngOnChanges() {
    this.startDate = new Date(this.startDate);
  }

  private capFirstChar(val: string) {
    return val.substring(0, 1) + val.substring(1).toLowerCase();
  }

  public isAnnual(): boolean {
    return this.recurrence && this.recurrence.recurrenceType === RecurrenceType.ANNUALLY;
  }

  public isMonthly() {
    return this.recurrence && this.recurrence.recurrenceType === RecurrenceType.MONTHLY;
  }

  public isWeekly() {
    return this.recurrence && this.recurrence.recurrenceType === RecurrenceType.WEEKLY;
  }

  public isDaily(): boolean {
    return this.recurrence && this.recurrence.recurrenceType === RecurrenceType.DAILY;
  }

  public isDayEnabled(day: string) {
    return this.recurrence.selectedDaysOfWeek.indexOf(day) > -1;
  }

  public dayOfWeekChanged(day: string) {
    if (this.isDayEnabled(day)) {
      const indexOf = this.recurrence.selectedDaysOfWeek.indexOf(day);
      this.recurrence.selectedDaysOfWeek.splice(indexOf, 1);
    } else {
      this.recurrence.selectedDaysOfWeek.push(day);
    }
  }

  public getSelectedDaysAsString(): string {
    return this.recurrence.selectedDaysOfWeek.map(day => this.capFirstChar(day)).join(', ');
  }

  public getMonth(): number {
    return this.utilService.isValidDate(this.startDate) && this.startDate.getMonth() + 1;
  }

  public getDay(): number {
    return this.utilService.isValidDate(this.startDate) && this.startDate.getDate();
  }
}
