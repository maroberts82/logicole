import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LoggerService, LoginService, StateNavigationService} from '@lc-services/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {ModalModule} from 'ngx-bootstrap/modal';
import {LcDataWrapperComponent} from '@lc-common-components';
import {NgxBootstrapModule} from '../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {AssetLookupService} from '../services/asset-lookup.service';
import {PipesModule} from '../../../pipes/pipes.module';
import {PermissionService} from '../../../services/permission.service';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {MinimumEssentialCharacteristicsComponent} from './minimum-essential-characteristics.component';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {LoginServiceMock} from '../../../services/core/login.service.mock';
import {MinimumEssentialCharacteristicsApiService} from './services/minimum-essential-characteristics-api.service';
import {MinimumEssentialCharacteristicsApiServiceMock} from './services/minimum-essential-characteristics-api.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';

describe('MinimumEssentialCharacteristicsComponent', () => {
  let component: MinimumEssentialCharacteristicsComponent;
  let fixture: ComponentFixture<MinimumEssentialCharacteristicsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        ModalModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        LcDataWrapperComponent,
        MinimumEssentialCharacteristicsComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        AssetLookupService,
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: MinimumEssentialCharacteristicsApiService, useClass: MinimumEssentialCharacteristicsApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MinimumEssentialCharacteristicsComponent);
    component = fixture.componentInstance;
    setTimeout(() => {
      if (component.mecDataWrapper) {
        component.mecDataWrapper.populateDataList = function (testArray) {
        };
      }
      fixture.detectChanges();
    });
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
