import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcExpandCollapseWithEditComponent} from './lc-expand-collapse-with-edit.component';
import {ItemServiceMock} from '../../../../item-management/services/item.service.mock';
import {ItemService} from '../../../../item-management/services/item.service';
import {ItemUpdateService} from '../../../../item-management/services/item-update.service';
import {AuthenticationService, LoggerService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {ExpandCollapseEditService} from './services/expand-collapse-edit.service';
import {HttpClient, HttpHandler} from '@angular/common/http';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../../../services/loader.service';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';

describe('LcExpandCollapseWithEditComponent', () => {
  let component: LcExpandCollapseWithEditComponent;
  let fixture: ComponentFixture<LcExpandCollapseWithEditComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [
        LcExpandCollapseWithEditComponent,
      ],
      providers: [
        ExpandCollapseEditService,
        ItemUpdateService,
        LoggerService,
        HttpClient,
        HttpHandler,
        LoaderService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
      ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcExpandCollapseWithEditComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
