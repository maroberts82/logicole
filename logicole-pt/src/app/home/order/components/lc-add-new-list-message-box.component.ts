import {Component, EventEmitter, OnDestroy, Output, ViewChild} from '@angular/core';
import {MessageBoxConfiguration} from '@lc-app-models';
import {Subject} from 'rxjs';
import {ButtonTypeEnum, LcMessageBox2Component} from '@lc-common-components';
import {takeUntil} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';
import {ListService} from '../lists/services/list.service';
import {Wishlist} from '../lists/models/wishlist.model';

@Component({
  selector: 'lc-add-new-list-message-box',
  templateUrl: './lc-add-new-list-message-box.component.html'
})
export class LcAddNewListMessageBoxComponent implements OnDestroy{
  @Output() public saveList: EventEmitter<Wishlist> = new EventEmitter();

  @ViewChild('newListMessageBox', { static: true })
  public messageBox: LcMessageBox2Component;
  public messageConfig: MessageBoxConfiguration = {
    showButtons: 'showOkCancelButtons',
    parentCloseModal: true
  };

  public newListName: string;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private notificationService: NotificationService,
              public listService: ListService) {}

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public messageBoxClose() {
    this.messageBox.hideDialog();
  }

  public messageBoxOpen() {
    this.messageBox.showDialog();
  }

  public saveNewList(buttonType: ButtonTypeEnum) {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.isNewListValid()) {
        this.listService.saveWishlist(this.newListName)
          .pipe(takeUntil(this.destroy$))
          .subscribe(result => {
            this.listService.wishLists.push(result);
            this.saveList.emit(result);
            this.newListName = '';
            this.messageBoxClose();
          });
      }
    } else if (ButtonTypeEnum.Cancel === buttonType) {
      this.newListName = '';
      this.messageBoxClose();
    }
  }

  private isNewListValid() {
    if (this.newListName) {
      return true;
    } else {
      this.notificationService.errorMsg('Please provide a List name.');
      return false;
    }
  }

}
