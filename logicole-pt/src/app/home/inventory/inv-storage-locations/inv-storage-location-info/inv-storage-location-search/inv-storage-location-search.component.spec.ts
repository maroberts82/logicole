import { waitForAsync, ComponentFixture, TestBed } from '@angular/core/testing';

import { InvStorageLocationSearchComponent } from './inv-storage-location-search.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LocationService} from '../../../services/location.service';
import {LocationServiceMock} from '../../../services/location.service.mock';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('InvStorageLocationSearchComponent', () => {
  let component: InvStorageLocationSearchComponent;
  let fixture: ComponentFixture<InvStorageLocationSearchComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ InvStorageLocationSearchComponent ],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: LocationService, useClass: LocationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvStorageLocationSearchComponent);
    component = fixture.componentInstance;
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
