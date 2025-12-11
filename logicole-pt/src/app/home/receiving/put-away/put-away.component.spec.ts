import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LoggerService} from '@lc-services/*';
import {PipesModule} from '../../../pipes/pipes.module';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {PutAwayComponent} from './put-away.component';
import {PutAwayApiService} from './services/putaway-api.service';
import {PutAwayService} from './services/putaway.service';
import {LocationService} from '../../inventory/services/location.service';
import {LocationServiceMock} from '../../inventory/services/location.service.mock';
import {PutAwayApiServiceMock} from './services/putaway-api.service.mock';
import {PutAwayServiceMock} from './services/putaway.service.mock';
import {PutAway} from '../models/put-away.model';

describe('PutAwayComponent', () => {
  let component: PutAwayComponent;
  let fixture: ComponentFixture<PutAwayComponent>;
  let loggerService: LoggerService;
  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        FormsModule,
        PipesModule.forRoot(),
        NavigationTestModule.forRoot(),
        HttpTestModule.forRoot(),
        BrowserAnimationsModule],
      declarations: [PutAwayComponent],
      providers: [
        LoggerService,
        {provide: LocationService, useClass: LocationServiceMock},
        {provide: PutAwayApiService, useClass: PutAwayApiServiceMock},
        {provide: PutAwayService, useClass: PutAwayServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PutAwayComponent);
    component = fixture.componentInstance;
    const putAway = new PutAway({
      itemDescription: 'Bsin Eme 500ml Grad Grft Pls Ltx',
      createdDateFormatted: '2021-03-25',
      enterpriseProductIdentifier: '10080196037742',
      queuedForPutQty: 1,
      packageUnitDescription: 'Case of 250 Each',
      unitPrice: .11
    } as any);
    component.putAwayDisplayList = [putAway];

    spyOn(component, 'loadInventoryOwners').and.callFake(() => {});
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});

