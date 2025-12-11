import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MilitaryStandard1691DetailsComponent} from './military-standard-1691-details.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssetLookupService} from '../../../services/asset-lookup.service';
import {AssetLookupApiService} from '../../../services/asset-lookup-api.service';
import {AssetLookupApiServiceMock} from '../../../services/asset-lookup-api.service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {LcDataWrapperComponent} from '@lc-common-components';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {ModalModule} from 'ngx-bootstrap/modal';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {Transition} from '@uirouter/core';

describe('MilitaryStandard1691DetailsComponent', () => {
  let component: MilitaryStandard1691DetailsComponent;
  let fixture: ComponentFixture<MilitaryStandard1691DetailsComponent>;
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
        MilitaryStandard1691DetailsComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        AssetLookupService,
        {provide: AssetLookupApiService, useClass: AssetLookupApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        }
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MilitaryStandard1691DetailsComponent);
    component = fixture.componentInstance;
    setTimeout(() => {
      if (component.electricalDataWrapper) {
        component.electricalDataWrapper.populateDataList = function (testArray) {
        };
      }
      fixture.detectChanges();
    });
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
