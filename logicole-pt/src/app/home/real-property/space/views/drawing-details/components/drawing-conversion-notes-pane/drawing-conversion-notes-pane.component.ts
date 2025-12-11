import {Component, OnInit, ViewChild} from '@angular/core';
import {Note} from '@lc-app-models';
import {SpaceApiService} from '../../../../../services/space-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcExportSettings} from '@lc-common-components';
import {FloorService} from '../../../../../services/floor.service';
import {SpaceService} from '../../../../../services/space.service';

@Component({
  selector: 'lc-drawing-conversion-notes-pane',
  templateUrl: './drawing-conversion-notes-pane.component.html'
})
export class DrawingConversionNotesPaneComponent implements OnInit {

  @ViewChild('notesDataWrapper')
  public notesDataWrapperComponent: LcDataWrapperComponent;

  public notesId: string = 'conversionNotes';
  public isLoading: boolean = false;

  public allNotes: Array<Note> = [];
  public filteredNotes: Array<Note> = [];

  public notesDataWrapperSettings: LcDataWrapperSettings = {
    id: 'notesDataWrapper',
    title: 'Conversion Notes',
    titleIcon: 'fas fa-sticky-note',
    headerButtons: [],
    contentSettings: {
      contentViews: [
        {id: 'Errors', label: 'Errors', showFiltering: true, showSorting: true, showPagination: true},
        {id: 'Warnings', label: 'Warnings', showFiltering: true, showSorting: true, showPagination: true},
        {id: 'Information', label: 'Information', showFiltering: true, showSorting: true, showPagination: true},
        {id: 'All', label: 'All', showFiltering: true, showSorting: true, showPagination: true}
      ],
      defaultViewId: 'Errors',
      ariaLabel: 'Update the selection to change the displayed level of the data.',
      currentSelectionInAriaLabel: true
    },
    dataFields: [
      {name: 'dateCreated', label: 'Date Created', sortable: true, filterable: true, exportable: true, dataType: 'date'},
      {name: 'section', label: 'Level', sortable: true, filterable: true, exportable: true},
      {name: 'fullName', label: 'User', sortable: false, filterable: false, exportable: true},
      {name: 'noteText', label: 'Note ', sortable: false, filterable: true, exportable: true}
    ],
    filterSettings: {
      placeholder: 'Filter Conversion Notes',
      ariaLabel: 'Filter Conversion Notes'
    },
    sortSettings: {
      sortDirection: '-',
      defaultSortField: 'dateCreated'
    }, exportSettings: {
      generateHeaders: true,
      fileName: 'conversion_notes',
    },
    paginationSettings: {
      itemsPerPage: 10 // This is the default but is customizable
    },
    showRefresh: false
  };

  public currentViewState: string = 'Errors';

  constructor(public floorService: FloorService,
              private spaceApiService: SpaceApiService,
              private spaceService: SpaceService) {

  }

  public ngOnInit() {
    this.setDefaultsForDataWrapper();
    this.loadData();
  }

  public loadData(): void {
    this.isLoading = true;
    this.spaceService.getFloorById(this.floorService.selectedFloor.id).subscribe(floor => {
      this.allNotes = floor.conversionNotes;

      if (this.allNotes){
        this.allNotes.forEach((note) => note['fullName'] = this.getUserName(note));
        this.applyFilter();
      }

      this.isLoading = false;
    }, () => {
      this.isLoading = false;
    });
  }

  public getUserName(note: Note): string {
    let name: string;
    if ((note.lastName.includes('MDB')) || (note.firstName.includes('MDB'))) {
      name = 'System';
    } else {
      name = note.firstName + ' ' + note.lastName;
    }
    return name;
  }

  private setDefaultsForDataWrapper(): void {
    this.notesDataWrapperSettings.sortSettings.sortDirection = '-';

    if (this.notesId) {
      this.notesDataWrapperSettings.id = this.notesId + 'NotesDataWrapper';
    }

    this.notesDataWrapperSettings.headerButtons = [];
  }

  public contentViewChanged(viewId: string): void {
    this.currentViewState = viewId;
    this.applyFilter();
  }

  public onNotesDisplayUpdated(data: Note[]): void {
    this.filteredNotes = data.length ? data : [];
  }

  public applyFilter(): void {
    switch (this.currentViewState) {
      case 'All':
        this.filteredNotes = this.allNotes.slice(0);
        break;
      case 'Errors':
        this.filteredNotes = this.filterSection('Error');
        break;
      case 'Warnings':
        this.filteredNotes = this.filterSection('Warning');
        break;
      case 'Information':
        this.filteredNotes = this.filterSection('Information');
        break;
    }

    if (this.notesDataWrapperComponent) {
      this.notesDataWrapperComponent.populateDataList(this.filteredNotes);
    }
  }

  private filterSection(filterText: string): Array<Note> {
    const filter: string = filterText.toLowerCase();
    return this.allNotes.filter(note => {
      let match: boolean = false;
      const value: string = note.section.toLowerCase();
      if (value.includes(filter)) {
        match = true;
      }
      return match;
    });
  }
}
