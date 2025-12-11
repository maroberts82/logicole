import { Component, OnInit } from '@angular/core';

@Component({
  selector: 'lc-space-audit-filter',
  templateUrl: './space-audit-filter.component.html'
})
export class SpaceAuditFilterComponent implements OnInit {
  public userSpecifiedDays: number = 90;

  public overdueOptionSelected: boolean = false;
  public dueInOptionSelected: boolean = false;
  public allOptionSelected: boolean = true;
  public selectedValue: number;

  constructor() {
  }

  public ngOnInit(): void {
  }

  public isOverdueSelected(): boolean {
    return this.overdueOptionSelected;
  }

  public isDueInSelected(): boolean {
    return this.dueInOptionSelected;
  }

  public isAllSelected(): boolean {
    return this.allOptionSelected;
  }

  public selectOverdue(): void {
    this.overdueOptionSelected = true;
    this.allOptionSelected = false;
    this.dueInOptionSelected = false;
  }

  public selectDueIn(days: number = 90): void {
    this.userSpecifiedDays = days;
    this.dueInOptionSelected = true;
    this.allOptionSelected = false;
    this.overdueOptionSelected = false;
  }

  public selectAll(): void {
    this.allOptionSelected = true;
    this.dueInOptionSelected = false;
    this.overdueOptionSelected = false;
  }

  public buildFilter(): any {
    if (!this.isAllSelected()) {
      const propertyName: string = 'lastAuditDate';
      const propertyValues: Date[] = [];
      let method: string = 'between';

      const currentDate: Date = new Date();
      const startDate: Date = new Date(currentDate.setFullYear(currentDate.getFullYear() - 1));
      propertyValues.push(startDate);

      if (this.isDueInSelected()) {
        const endDate: Date = new Date(startDate);
        endDate.setDate(endDate.getDate() + this.userSpecifiedDays);
        propertyValues.push(endDate);
        method = 'between';
      } else if (this.isOverdueSelected()) {
        method = 'lt';
      }

      return {
        propName: propertyName,
        propValues: propertyValues,
        method: method
      };
    }
  }

  public reset(): void {
    this.selectAll();
  }
}
