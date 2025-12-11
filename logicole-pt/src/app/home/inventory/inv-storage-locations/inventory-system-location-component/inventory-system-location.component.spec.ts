import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {InventorySystemLocationComponent} from './inventory-system-location.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LocationService} from '../../services/location.service';
import {LocationServiceMock} from '../../services/location.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';

describe('InventorySystemLocationComponent', () => {
  let component: InventorySystemLocationComponent;
  let fixture: ComponentFixture<InventorySystemLocationComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [InventorySystemLocationComponent],
      providers: [
        LoggerService,
        {provide: LocationService, useClass: LocationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);

  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InventorySystemLocationComponent);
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
