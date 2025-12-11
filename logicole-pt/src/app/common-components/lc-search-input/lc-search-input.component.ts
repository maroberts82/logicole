import {Component, ElementRef, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {PermissionService} from '../../services/permission.service';
import {UtilService} from '../../services/util.service';

@Component({
  selector: 'lc-search-input',
  templateUrl: './lc-search-input.component.html'
})
export class LcSearchInputComponent implements OnInit {

  @Input() public newButtonTitle: string;
  @Input() public newButtonText: string;
  @Input() public newButtonId: string = 'newItem';
  @Input() public newButtonElementCheck: string = 'noButton';
  @Input() public inputId: string = 'searchInput';
  @Input() public inputPlaceholder: string = 'Enter your search text here';
  @Input() public inputSearchText: string;
  @Input() public validateEvent: boolean;
  @Input() public searchDisabled: boolean;
  @Input() public showScannerSwitch: boolean;
  @Input() public scannerSwitchValue: boolean;
  @Input() public searchableFields: string[];
  @Output() public searchCallback = new EventEmitter<string>();
  @Output() public newCallback = new EventEmitter();
  @Output() public clearCallback = new EventEmitter();
  @Output() public keyupCallBack = new EventEmitter();
  @Output() public setScanModeCallBack = new EventEmitter();
  @Output() public clearAndSetFocusCallBack = new EventEmitter();

  @ViewChild('inputSearchElement') public inputSearchElement: ElementRef;

  public isNewButtonShown: boolean = false;
  public isSwitchOn: boolean = false;

  constructor(private permissionService: PermissionService,
              private utilService: UtilService) { }

  public ngOnInit() {
    this.isSwitchOn = this.scannerSwitchValue;
    this.checkNewButtonPermission();
  }

  public onNewClick() {
    this.newCallback.emit();
  }

  public onSearchClick() {
    this.searchCallback.emit(this.inputSearchText);
  }

  public onKeyup() {
    this.keyupCallBack.emit(this.inputSearchText);
  }

  public onClearSearchClick() {
    this.inputSearchText = null;
    this.clearCallback.emit();
    if (this.isSwitchOn) {
      this.onClearAndSetFocus();
    }
  }

  public onSetScanModeChanged(scannerSwitch: boolean) {
    this.setScanModeCallBack.emit(scannerSwitch);
    this.onClearAndSetFocus();
  }

  public onClearAndSetFocus() {
    this.inputSearchText = null;
    setTimeout(() => {
      this.inputSearchElement.nativeElement.focus();
    });
  }


  public validate($event: KeyboardEvent) {
    if (this.validateEvent) {
      const key = $event.code;
      const regex = /[]|\./;
      if (!regex.test(key)) {
        $event.returnValue = false;
        if ($event.preventDefault) {
          $event.preventDefault();
        }
      }
    }
  }



  private checkNewButtonPermission() {
    if (this.utilService.isStringNullOrEmpty(this.newButtonElementCheck)){
      this.isNewButtonShown = true;
    } else {
      const isAllowed = this.permissionService.checkElements(this.newButtonElementCheck);
      if (isAllowed){
        this.isNewButtonShown = true;
      }
    }
  }
}
