import {
  Component,
  EventEmitter,
  forwardRef,
  Input,
  OnChanges,
  OnInit,
  Output,
  Renderer2,
  SimpleChanges,
  TemplateRef
} from '@angular/core';
import {PaginationLinkContext, PaginationNumberLinkContext} from 'ngx-bootstrap/pagination/models';
import {PageChangedEvent} from 'ngx-bootstrap/pagination/pagination.component';
import {ControlValueAccessor, NG_VALUE_ACCESSOR, NgModel} from '@angular/forms';

@Component({
  selector: 'lc-pagination2',
  templateUrl: './lc-pagination2.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcPagination2Component),
      multi: true
    }
  ]
})
export class LcPagination2Component implements OnInit, ControlValueAccessor {

  @Input() public align: boolean;
  @Input() public boundaryLinks: boolean;
  @Input() public class: string;
  @Input() public contextLabel: string;
  @Input() public customFirstTemplate: TemplateRef<PaginationLinkContext>;
  @Input() public customLastTemplate: TemplateRef<PaginationLinkContext>;
  @Input() public customNextTemplate: TemplateRef<PaginationLinkContext>;
  @Input() public customPageTemplate: TemplateRef<PaginationNumberLinkContext>;
  @Input() public customPreviousTemplate: TemplateRef<PaginationLinkContext>;
  @Input() public directionLinks: boolean;
  @Input() public disabled: boolean;
  @Input() public firstText: string;
  @Input() public itemsPerPage: number;
  @Input() public lastText: string;
  @Input() public maxSize: number;
  @Input() public nextText: string;
  @Input() public pageBtnClass: string;
  @Input() public previousText: string;
  @Input() public rotate: boolean;
  @Input() public totalItems: number;

  public lcValue: any;

  @Output() public numPages: EventEmitter<number> = new EventEmitter<number>();
  @Output() public pageChanged: EventEmitter<PageChangedEvent> = new EventEmitter<PageChangedEvent>();

  public onTouched: any = () => {};
  public onChange: any = () => {};

  constructor() {
  }

  public ngOnInit(): void {
  }

  public writeValue(page: any): void {
    this.lcValue = page;
  }

  public registerOnChange(fn: () => void): void {
    this.onChange = fn;
  }

  public registerOnTouched(fn: () => void): void {
    this.onTouched = fn;
  }

  public setDisabledState(isDisabled: boolean): void {
    this.disabled = isDisabled;
  }

  public lcPageChanged(newPage: PageChangedEvent) {
    this.lcValue = newPage.page;
    this.onChange(this.lcValue);
    this.pageChanged.emit(newPage);
  }
}
