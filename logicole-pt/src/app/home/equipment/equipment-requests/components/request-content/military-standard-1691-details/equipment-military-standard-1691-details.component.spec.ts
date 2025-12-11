import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LcDataWrapperComponent} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {ModalModule} from 'ngx-bootstrap/modal';
import {LoggerService} from '@lc-logger-service';
import {Transition} from '@uirouter/core';
import {EquipmentMilitaryStandard1691DetailsComponent} from './equipment-military-standard-1691-details.component';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {RequestService} from '../../../services/request.service';
import {RequestApiService} from '../../../services/request-api.service';
import {RequestApiServiceMock} from '../../../services/request-api.service.mock';
import {LoginService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {RequestServiceMock} from '../../../services/request.service.mock';

describe('EquipmentMilitaryStandard1691DetailsComponent', () => {
  let component: EquipmentMilitaryStandard1691DetailsComponent;
  let fixture: ComponentFixture<EquipmentMilitaryStandard1691DetailsComponent>;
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
        EquipmentMilitaryStandard1691DetailsComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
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
    fixture = TestBed.createComponent(EquipmentMilitaryStandard1691DetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
