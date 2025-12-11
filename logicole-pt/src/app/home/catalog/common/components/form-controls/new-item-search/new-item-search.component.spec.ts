import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {AuthenticationService, LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {FormsModule, NgForm} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LcSelectInputComponent, LcTextAreaInputComponent, LcTextInputComponent, LcTypeaheadComponent} from '@lc-common-components';
import {NewItemSearchComponent} from './new-item-search.component';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {ItemService} from '../../../../item-management/services/item.service';
import {ItemApiService} from '../../../../item-management/services/item-api.service';
import {StorageService} from '../../../../../../services/storage.service';
import {WindowService} from '../../../../../../services/window.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {AbiTypeaheadServiceMock} from '../../../../../jmlfdc-admin/abi-management/services/abi-typeahead.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../../../services/loader.service';
import {AbiTypeaheadApiService} from '../../../../../jmlfdc-admin/abi-management/services/abi-typeahead-api.service';


describe('NewItemSearchComponent', () => {
  let component: NewItemSearchComponent;
  let fixture: ComponentFixture<NewItemSearchComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpClientTestingModule,
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule],
      declarations: [
        NewItemSearchComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
        LcTypeaheadComponent,
        LcTextAreaInputComponent,
      ],
      providers: [
        ItemService,
        LoggerService,
        ItemApiService,
        LoaderService,
        StorageService,
        WindowService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: AbiTypeaheadApiService, useClass: AbiTypeaheadServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(NewItemSearchComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
