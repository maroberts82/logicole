import {AfterContentChecked, Component, Input, OnInit, ViewChild} from '@angular/core';
import {EquipmentRecord} from '../../models/equipment-record.model';
import {LcDataWrapperSettings} from '../../../../../common-components/lc-data-wrapper/model';
import {LcDataWrapperComponent} from '@lc-common-components';

@Component({
  selector: 'lc-equipment-record-notes',
  templateUrl: './notes.component.html'
})
export class NotesComponent implements AfterContentChecked {

  @Input() public currentEquipmentRecord: EquipmentRecord;

  @ViewChild('equipNotesWrapper', { static: true })
  public equipNotesWrapper: LcDataWrapperComponent;
  public notesWrapperSettings: LcDataWrapperSettings = {
    id: 'notesWrapper',
    title: 'Notes',
    filterSettings: {
      fields: [
        'meNotesDate',
        'meNotesText',
        'meNoteAuthrNm'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'meNotesDate', label: 'Date'},
        {name: 'meNotesText', label: 'Note'},
        {name: 'meNoteAuthrNm', label: 'Entered By'},
      ],
      sortDirection: '-',
      defaultSortField: 'meNotesDate'
    },
    paginationSettings: {
      itemsPerPage: 20
    },
    showRefresh: false
  };
  public notes: any[] = [];

  constructor() {
  }

  public ngAfterContentChecked(): void {
    if ((!this.currentEquipmentRecord.notes || this.currentEquipmentRecord.notes.length > 0) && this.notes.length === 0) {
      this.notes = this.currentEquipmentRecord.notes;
      this.equipNotesWrapper.populateDataList(this.notes);
    }
  }

  public notesDataDisplayUpdated(data: any): void {
    this.notes = data.length ? data : [];
  }

}
