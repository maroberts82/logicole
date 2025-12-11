import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AuthoritativeSpaceAndEquipmentCriteriaComponent} from './authoritative-space-and-equipment-criteria.component';
import {AssetLookupApiService} from '../../../services/asset-lookup-api.service';
import {AssetLookupApiServiceMock} from '../../../services/asset-lookup-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {ModalModule} from 'ngx-bootstrap/modal';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LcDataWrapperComponent} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {AssetLookupService} from '../../../services/asset-lookup.service';

describe('AuthoritativeSpaceAndEquipmentCriteriaComponent', () => {
  let component: AuthoritativeSpaceAndEquipmentCriteriaComponent;
  let fixture: ComponentFixture<AuthoritativeSpaceAndEquipmentCriteriaComponent>;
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
        LcDataWrapperComponent, AuthoritativeSpaceAndEquipmentCriteriaComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        AssetLookupService,
        LoggerService,
        {provide: AssetLookupApiService, useClass: AssetLookupApiServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AuthoritativeSpaceAndEquipmentCriteriaComponent);
    component = fixture.componentInstance;
    component.authSecDataWrapper.populateDataList = function (testArray) {
    };
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
