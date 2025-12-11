import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MilitaryStandard1691Component} from './military-standard-1691.component';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {AssetLookupApiService} from '../../../services/asset-lookup-api.service';
import {AssetLookupApiServiceMock} from '../../../services/asset-lookup-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssetLookupService} from '../../../services/asset-lookup.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {ModalModule} from 'ngx-bootstrap/modal';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LcDataWrapperComponent} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';

describe('MilitaryStandard1691Component', () => {
  let component: MilitaryStandard1691Component;
  let fixture: ComponentFixture<MilitaryStandard1691Component>;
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
        MilitaryStandard1691Component
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        AssetLookupService,
        LoggerService,
        {provide: AssetLookupApiService, useClass: AssetLookupApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MilitaryStandard1691Component);
    component = fixture.componentInstance;
    component.milStd1691DataWrapper.populateDataList = function (testArray) {
    };
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
