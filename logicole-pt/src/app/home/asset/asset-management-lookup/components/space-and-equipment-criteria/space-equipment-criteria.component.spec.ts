import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {SpaceEquipmentCriteriaComponent} from './space-equipment-criteria.component';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {LoggerService, LoginService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../home-components/my-profile.component.spec';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {AssetLookupApiService} from '../../../services/asset-lookup-api.service';
import {AssetLookupApiServiceMock} from '../../../services/asset-lookup-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {ModalModule} from 'ngx-bootstrap/modal';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LcDataWrapperComponent} from '@lc-common-components';
import {AssetLookupService} from '../../../services/asset-lookup.service';

describe('SpaceEquipmentCriteriaComponent', () => {
  let component: SpaceEquipmentCriteriaComponent;
  let fixture: ComponentFixture<SpaceEquipmentCriteriaComponent>;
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
        SpaceEquipmentCriteriaComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        AssetLookupService,
        LoggerService,
        {provide: AssetLookupApiService, useClass: AssetLookupApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceEquipmentCriteriaComponent);
    component = fixture.componentInstance;
    component.secDataWrapper.populateDataList = function (testArray) {
    };
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
