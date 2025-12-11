import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FacilityFloorsViewFloorplansComponent} from './facility-floors-view-floorplans.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FloorServiceMock} from 'app/home/real-property/services/floor.service.mock';
import {FloorService} from 'app/home/real-property/services/floor.service';
import {FacilityFloorHeaderComponent} from '../facility-floor-header/facility-floor-header.component';

describe('FacilityFloorsViewFloorplansComponent', () => {
  let component: FacilityFloorsViewFloorplansComponent;
  let fixture: ComponentFixture<FacilityFloorsViewFloorplansComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [],
      declarations: [
        FacilityFloorHeaderComponent,
        FacilityFloorsViewFloorplansComponent
      ],
      providers: [
        LoggerService,
        {provide: FloorService, useClass: FloorServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityFloorsViewFloorplansComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });


  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
