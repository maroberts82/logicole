import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {DeltaUpdateStringListComponent} from './delta-update-string-list.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiUtilityApiServiceMock} from '../../services/abi-utility-api.service.mock';

describe('DeltaUpdateStringListComponent', () => {
  let component: DeltaUpdateStringListComponent;
  let fixture: ComponentFixture<DeltaUpdateStringListComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [DeltaUpdateStringListComponent],
      providers: [
        LoggerService,
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DeltaUpdateStringListComponent);
    component = fixture.componentInstance;
    component.duslId = 'test';
    component.duslLabel = 'test';
    component.duslDeltaRecord = {test: ['A', 'a']};
    component.duslStagingRecord = {test: ['B', 'b']};
    component.duslPropertyName = 'test';
    component.duslSelectedRecord = {test: ['A', 'a']};
    component.printFunction = data => data;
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
