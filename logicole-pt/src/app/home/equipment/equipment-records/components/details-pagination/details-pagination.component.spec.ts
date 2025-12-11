import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {DetailsPaginationComponent} from './details-pagination.component';
import {CommonModule} from '@angular/common';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {NavigationTestModule} from '@lc-test-modules';
import {EquipmentRecordPaginationService} from '../../services/equipment-record-pagination.service';

describe('DetailsPaginationComponent', () => {
  let component: DetailsPaginationComponent;
  let fixture: ComponentFixture<DetailsPaginationComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [CommonModule, NavigationTestModule.forRoot()],
      declarations: [DetailsPaginationComponent],
      providers: [EquipmentRecordPaginationService, LoggerService],
      schemas: [NO_ERRORS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DetailsPaginationComponent);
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
  }), 10000);
});
