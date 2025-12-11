// import { Component, OnInit } from '@angular/core';
// import {ContentConstants} from '@lc-constants/*';
//
// @Component({
//   selector: 'lc-acquisition-date-range-filter',
//   templateUrl: './acquisition-date-range-filter.component.html'
// })
// export class AcquisitionDateRangeFilterComponent implements OnInit {
//   public ACQUISITION_DATE_PLACEHOLDER: string = ContentConstants.STANDARD_DATE_PLACEHOLDER;
//   public ACQUISITION_DATE_FORMAT: string = ContentConstants.STANDARD_DATE_FORMAT;
//   public userSpecifiedFromDate: Date;
//   public userSpecifiedToDate: Date;
//
//   private allValuesOption: number = 0;
//   private rangeOption: number = 1;
//   private selectedValue: number;
//   public showFromDefault: boolean = false;
//   public fromDefaultDate: Date = new Date('January 1, 1900');
//
//   constructor() {
//   }
//
//   public ngOnInit(): void {
//     this.selectedValue = this.allValuesOption;
//     this.userSpecifiedFromDate = new Date();
//     this.userSpecifiedToDate = new Date();
//     this.initCalander();
//   }
//
//   public isAllValuesSelected(): boolean {
//     return this.selectedValue === this.allValuesOption;
//   }
//
//   public isRangeSelected(): boolean {
//     return this.selectedValue === this.rangeOption;
//   }
//
//   public selectAllValues(): void {
//     this.selectedValue = this.allValuesOption;
//   }
//
//   public selectRange(): void {
//     this.selectedValue = this.rangeOption;
//   }
//
//   public buildFilter(): any {
//     if (this.isRangeSelected()) {
//       this.userSpecifiedToDate.setHours(0, 0, 0, 0);
//       this.userSpecifiedToDate.setHours(23, 59, 59, 0);
//       return {
//         operator: 'and',
//         fieldValues: [],
//         fromDate: {
//           field: 'acquisitionDate',
//           value: null,
//           dateValue: this.userSpecifiedFromDate,
//           numericValue: 0,
//           operator: 'GREATER_THAN_EQUALS'
//         },
//         toDate: {
//           field: 'acquisitionDate',
//           value: null,
//           dateValue: this.userSpecifiedToDate,
//           numericValue: 0,
//           operator: 'LESS_THAN_EQUALS'
//         }
//       };
//     } else {
//       return {};
//     }
//   }
//
//   private isFromDateValid(): boolean {
//     return !(this.userSpecifiedFromDate === undefined || this.userSpecifiedFromDate === null || this.userSpecifiedFromDate.toString() === 'Invalid Date');
//   }
//
//   private isToDateValid(): boolean {
//     if (this.userSpecifiedToDate === undefined || this.userSpecifiedToDate === null || this.userSpecifiedToDate.toString() === 'Invalid Date') {
//       return false;
//     } else if (this.userSpecifiedFromDate === undefined || this.userSpecifiedFromDate === null) {
//       this.showFromDefault = true;
//      this.userSpecifiedFromDate = this.fromDefaultDate;
//       return true;
//     } else {
//       return true;
//     }
//   }
//
//   public allowSearch(): boolean {
//     const allow: boolean = this.isAllValuesSelected() || (this.isToDateValid() && this.isFromDateValid());
//     if (allow && this.userSpecifiedFromDate === null) {
//       this.userSpecifiedFromDate = this.fromDefaultDate;
//     }
//     return allow;
//   }
//
//   public reset(): void {
//     this.ngOnInit();
//   }
//
//   private initCalander(): void {
//     const yesterday = new Date();
//     yesterday.setDate(yesterday.getDate() - 1);
//     this.userSpecifiedFromDate = yesterday;
//     this.userSpecifiedToDate = new Date();
//   }
//
//   public fromDateChanged(newDate?: Date) {
//     this.userSpecifiedFromDate = newDate;
//     this.isToDateValid();
//   }
// }
