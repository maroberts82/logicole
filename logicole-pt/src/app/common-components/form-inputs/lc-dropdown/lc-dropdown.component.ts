import {Component, EventEmitter, forwardRef, HostListener, Injector, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {AbstractControl, ControlValueAccessor, FormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR, NgControl, ValidationErrors} from '@angular/forms';
import {NgSelectComponent} from '@ng-select/ng-select';
import {SearchInput} from '../../../models/search-input.model';
import {Observable, Subject} from 'rxjs';
import {debounceTime, distinctUntilChanged, filter, finalize, takeUntil} from 'rxjs/operators';
import {SearchResult} from '../../../models/search-result.model';

@Component({
  selector: 'lc-dropdown',
  templateUrl: './lc-dropdown.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcDropdownComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcDropdownComponent),
      multi: true
    }
  ],
  styleUrls: ['./lc-dropdown.component.scss']
})
export class LcDropdownComponent implements OnInit, OnChanges, ControlValueAccessor, OnDestroy {
  @Input() public options: any[];
  @Input() public multiple: boolean = false;
  @Input() public closeOnSelect: boolean = true;
  @Input() public loading: boolean = false;
  @Input() public virtualScroll: boolean = false;
  @Input() public isRequired: boolean = false;
  @Input() public isReadOnly: boolean = false;
  @Input() public addTag: boolean = false;
  @Input() public loadingText: string;
  @Input() public noFilterCount: number;
  @Input() public placeHolder: string;
  @Input() public preSelectedValue: any[] | any;
  @Input() public notFoundText: string;
  @Input() public searchUntilTermFound: boolean = false;
  @Input() public label: string = 'This';
  @Input() public hideLabel: boolean = false;
  @Input() public inputId: string;
  @Input() public bufferSize = 50;
  @Input() public customFilterSearchFunction: (term: string, item: any) => boolean;

  @Output() public loadingChange: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Input() public isServerSide: boolean = false;
  @Input() public apiRequest: (searchInput: SearchInput) => Observable<SearchResult<any>>;
  @Input() public resetSearch$: Subject<void>;
  public total: number = 0;
  public beforeSearchTotal: number = 0;
  @Input() public initialSearch: string; // [needs work, not yet intuitive] will run an initial search based on default value (otherwise will run full search)
  private searchInput: SearchInput = new SearchInput();
  private optionSearchInput$: Subject<string> = new Subject<string>();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public bindValue: string;
  // What is shown in the UI
  @Input() public bindLabel: string;

  @Output() public valueChange = new EventEmitter<any>();
  @ViewChild(NgSelectComponent, {static: true}) public ngSelect: NgSelectComponent;
  @ViewChild('selectInput', {static: true}) public selectInput;

  public errorDisplayMsg: string = '';
  public lcValue: any;
  public itemsBuffer = [];
  public inputAttrs: { [key: string]: string };
  private numberOfItemsFromEndBeforeFetchingMore = 10;
  private parentControl: FormControl;

  public onTouched: any = () => {};
  public onChange: any = () => {};
  public validateFn: any = () => {};

  @HostListener('document:mouseup', ['$event'])
  @HostListener('document:keyup', ['$event'])
  public updateControl (event) {
    // Need timeout because we need to wait for the errorDisplayMsg to settle
    setTimeout(_ => {
      this.updateFormControlStateFromParent();
    });
  }

  constructor(private injector: Injector) {}

  public ngOnChanges(changes: SimpleChanges): void {
    if (!this.isServerSide) {
      const isRequiredChanges = changes['isRequired'];
      const isReadOnlyChanges = changes['isReadOnly'];
      if ((isRequiredChanges != null && isRequiredChanges.currentValue !== isRequiredChanges.previousValue)
        || (isReadOnlyChanges != null && isReadOnlyChanges.currentValue !== isReadOnlyChanges.previousValue)) {
        this.onChange(this.lcValue);
      }

      if (changes.options && this.virtualScroll) {
        this.itemsBuffer = (this.options) ? this.options.slice(0, this.bufferSize) : [];
      }

      if (changes.options && !this.virtualScroll) {
        this.itemsBuffer = this.options;
      }
    }

    this.validateFn = this.checkValidation();
  }

  public ngOnInit() {
    if (!this.notFoundText) {
      this.notFoundText = 'No results found';
    }
    this.preSelectValue();

    // Needed to Pass a11y checks
    this.inputAttrs = {
      'aria-label': this.label,
      'autocomplete': 'off'
    };

    const ngControl: NgControl = this.injector.get(NgControl, null);
    if (ngControl) {
      this.parentControl = ngControl.control as FormControl;
    }

    if (this.isServerSide) {
      this.initializeServerSideSearch();
    }
  }

  private preSelectValue() {
    if (this.preSelectedValue != null) {
      this.writeValue(this.preSelectedValue);
    }
  }

  private initializeServerSideSearch(): void {
    this.optionSearchInput$
      .pipe(takeUntil(this.destroy$),
            filter(term => term !== null && term.length > 0),
            distinctUntilChanged(),
            debounceTime(800))
      .subscribe(term => this.executeNewSearch(term));

    this.initialSearch ? this.executeNewSearch(this.initialSearch ) : this.executeNewSearch();
    this.initializeSearchUpdateIfDefined();
    this.initializeClear();
  }

  private initializeSearchUpdateIfDefined(): void {
    if (this.resetSearch$) {
      this.resetSearch$
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => this.resetSearch());
    }
  }

  private initializeClear(): void {
    this.valueChange
      .pipe(takeUntil(this.destroy$),
            filter(value => !value))
      .subscribe(() => this.clear());
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public registerOnChange(fn: any): void {
    this.onChange = fn;
  }

  public registerOnTouched(fn: any): void {
    this.onTouched = fn;
  }

  public setDisabledState(isDisabled: boolean): void {
    this.ngSelect.setDisabledState(isDisabled);
  }

  public writeValue(obj: any): void {
    this.lcValue = obj;
  }

  public validate(ctrl: AbstractControl): ValidationErrors | null {
    const errorMsg = this.validateFn(ctrl);
    return errorMsg;
  }

  public checkValidation() {
    return (ctrl: AbstractControl) => {
      if (ctrl.untouched) {
        ctrl.markAsPristine();
      }
      let err = null;

      const isCtrlArray = Array.isArray(ctrl.value);
      if ((this.isRequired && !this.isReadOnly && !ctrl.value) || (this.isRequired && isCtrlArray && ctrl.value.length === 0)) {
        this.errorDisplayMsg = `${this.label} is required.`;
        err = {
          requiredFieldError: {
            errorMsg: this.label + ' is a required field.'
          }
        };
      }
      return err;
    };
  }

  public onEmitChange($event: any) {
    this.onChange($event);
    this.valueChange.emit($event);
  }

  private clear(): void {
    this.resetSearch();
  }

  private resetSearch(): void {
    this.resetSearchOptions();
    this.beforeSearchTotal = 0;
    this.executeSearch();
  }

  public executeNewSearch(searchText?: string): void {
    searchText = searchText ? searchText : '';
    this.resetSearchOptions();
    this.searchInput.searchText = searchText;
    this.executeSearch();
  }

  private resetSearchOptions(): void {
    this.options = [];
    this.itemsBuffer = [];
    this.searchInput = new SearchInput();
    this.searchInput.resultSetOffset = 0;
    this.searchInput.resultSetSize = this.bufferSize;
    this.total = 0;
  }

  private executeSearch(): void {
    this.loading = true;
    this.loadingChange.emit(true);
    this.apiRequest(this.searchInput)
      .pipe(takeUntil(this.destroy$),
            finalize(() => {
              this.loading = false;
              this.loadingChange.emit(false);
            }))
      .subscribe(results => this.updateResults(results));
  }

  private getNextOffset(): number {
    let nextOffset = this.searchInput.resultSetOffset + this.bufferSize;
    nextOffset = nextOffset > this.total ? this.total : nextOffset;
    return nextOffset;
  }

  public updateResults(searchResult: SearchResult<any>): void {
    this.beforeSearchTotal = searchResult.total > this.beforeSearchTotal ? searchResult.total : this.beforeSearchTotal;
    this.total = searchResult.total;
    this.options = this.options.concat(searchResult.results);
    this.itemsBuffer = [].concat(this.options);
  }

  public onSearch($event: { term: string; items: any[] }) {
    // search until term found, if not, search will only look up anything that is loaded in the DOM.
    if (this.isServerSide) {
      this.searchForTermOnServer($event.term);
    } else if (this.searchUntilTermFound
      && (this.itemsBuffer.length < this.options.length)         // continue if buffer length is smaller that the main list
      && ($event.term.length > 0 && this.isTermWithinHiddenOptions($event.term))) {  // continue if search term not found in buffer
      this.fetchMore();
      this.onSearch($event);
    }
  }

  private searchForTermOnServer(term: string): void {
    if (this.options.length < this.beforeSearchTotal) {
      this.loading = true;
      this.resetSearchOptions();
      this.optionSearchInput$.next(term);
    }
  }

  private isTermWithinHiddenOptions(term: string): boolean {
    const restOfOptions = this.options.slice(this.itemsBuffer.length, this.options.length);
    return restOfOptions.filter((option) => (option[this.bindLabel] || option).includes(term)).length > 0;
  }

  public onScrollToEnd() {
    this.fetchMore();
  }

  public onScroll({ end }) {
    if (this.options.length <= this.itemsBuffer.length) {
      return;
    }

    if (end + this.numberOfItemsFromEndBeforeFetchingMore >= this.itemsBuffer.length) {
      this.fetchMore();
    }
  }

  private fetchMore() {
    if (this.isServerSide) {
      this.loadMoreOptions();
    } else {
      const len = this.itemsBuffer.length;
      const more = this.options.slice(len, this.bufferSize + len);
      this.itemsBuffer = this.itemsBuffer.concat(more);
    }
  }

  private loadMoreOptions(): void {
    this.searchInput.resultSetSize = this.bufferSize;
    this.searchInput.resultSetOffset = this.getNextOffset();

    if (this.options.length < this.total) {
      this.executeSearch();
    }
  }

  private updateFormControlStateFromParent(): void {
    if (this.parentControl != null) {
      if (this.parentControl.pristine) {
        this.selectInput.control.markAsPristine();
      } else if (this.parentControl.dirty) {
        this.selectInput.control.markAsDirty();
      }

      if (this.parentControl.touched) {
        this.selectInput.control.markAsTouched();
      } else if (this.parentControl.untouched) {
        this.selectInput.control.markAsUntouched();
      }
    }
  }

  public onBlur(event: any): void {
    this.onTouched(event);

    if (this.isServerSide && this.searchInput && this.searchInput.searchText && !this.lcValue) {
      this.resetSearch();
    }
  }
}
