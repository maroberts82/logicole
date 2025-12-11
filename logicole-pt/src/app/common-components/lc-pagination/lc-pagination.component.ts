import {Component, EventEmitter, Input, OnChanges, OnInit, Output} from '@angular/core';

@Component({
  selector: 'lc-pagination',
  templateUrl: 'lc-pagination.component.html',
  styleUrls: ['lc-pagination.component.scss']
})
export class LcPaginationComponent implements OnInit, OnChanges {

  // If possible, use lc-pagination2 instead of this component.

  @Input() public setPageSize: number; // OPTIONAL: This is the number of items you want on each page
  @Input() public align: string; // OPTIONAL: The ONLY options it accepts is 'right', 'left' or 'center'. Default is 'right'

  // These outputs will map to variables you have on your component where you're displaying your list.
  // Set them in your component and use them on your *ngFor like this:
  // *ngFor="let item of list | limitTo: listLimitStart: listLimitEnd

  @Output() public listLimitEnd = new EventEmitter<number>();
  @Output() public listLimitStart = new EventEmitter<number>();
  @Output() public pageChanged = new EventEmitter<{page: number, itemsPerPage: number}>();
  @Output() public currentPage = new EventEmitter<number>();

  private _setListSize: number;
  public currentPageIndex: number;
  public justify: string = 'justify-content-end';
  public listSize: number;
  public pages: number[];
  public pageSize: number = 25;
  public listEndIndex: number;
  public listStartIndex: number;
  public showStartPage: number;
  public showEndPage: number;

  constructor() { }

  get setListSize(): number {
    return this._setListSize;
  }

  @Input() // This is the total size of the list you want to put pagination on
  set setListSize(setListSize: number) {
    this._setListSize = setListSize;
    this.setArrayListSize();

    if (this.listStartIndex >= this.setListSize) {
      this.currentPageIndex = 0;
    } else {
      this.currentPageIndex = Math.floor(this.listStartIndex / this.pageSize);
    }

    this.setPageNavigation();
  }


  public emitChange() {
    // this.listLimitEnd.emit(this.listEndIndex);
    // this.listLimitStart.emit(this.listStartIndex);
    this.pageChanged.emit({page: this.currentPageIndex, itemsPerPage: this.pageSize});
    this.currentPage.emit(this.currentPageIndex);
  }

  public isPagesToLeft(): boolean {
    return this.currentPageIndex > 2 && this.pages.length > 3;
  }

  public isPagesToRight(): boolean {
    return this.currentPageIndex + 3 < this.pages.length;
  }

  public showFirstPageIndex(): boolean {
    return this.currentPageIndex > 1 && this.pages.length > 2;
  }

  public showLastPageIndex(): boolean {
    return this.currentPageIndex < this.pages.length - 2 && this.pages.length > 2;
  }

  public setPageIndex(newPageIndex, startIndex, endIndex) {
    this.currentPageIndex = newPageIndex;
    this.listStartIndex = startIndex;
    this.listEndIndex = endIndex;
    this.setPageNavigation();
    this.emitChange();
  }

  // This finds the number of pages it needs based on the length of item in the list and the number of
  // items per page
  public setPageCount(){
    this.pages = [];
    let length = Math.floor(this.listSize / this.pageSize);
    // If the listSize/pageSize has a remainder then there needs to be an extra page
    if (this.listSize / this.pageSize - length > 0) {
      length = length + 1;
    }

    for (let i = 0; i < length; i++){
      this.pages.push(i);
    }
  }

  private setPageNavigation() {
    if (this.pages && this.pages.length > 2 &&
      this.currentPageIndex > 0 &&
      this.currentPageIndex < this.pages.length) {
      this.showStartPage = this.currentPageIndex - 1;
      this.showEndPage = this.currentPageIndex + 2;
    } else {
      this.showStartPage = 0;
      this.showEndPage = 2;
    }
  }

  private setArrayListSize() {
    this.listSize = this.setListSize;
  }

  public ngOnChanges(changes){
    this.pageSize = this.setPageSize;
    this.setArrayListSize();
    this.setPageCount();
    this.setPageIndex(0, 0, this.pageSize);
  }

  public ngOnInit() {
    this.currentPageIndex = 0;
    if (this.align != null){
      if (this.align === 'left'){
        this.justify = 'justify-content-start';
      }
      if (this.align === 'center'){
        this.justify = 'justify-content-center';
      }
    }
    if (this.setPageSize != null){
      this.pageSize = this.setPageSize;
    }
  }

}
