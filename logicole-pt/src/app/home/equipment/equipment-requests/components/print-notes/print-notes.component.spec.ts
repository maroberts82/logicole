import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {PrintNotesComponent} from './print-notes.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {PipesModule} from '../../../../../pipes/pipes.module';

describe('PrintNotesComponent', () => {
  let component: PrintNotesComponent;
  let fixture: ComponentFixture<PrintNotesComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [PipesModule.forRoot()],
      declarations: [PrintNotesComponent],
      providers: [LoggerService]
    })
      .compileComponents();
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PrintNotesComponent);
    component = fixture.componentInstance;
    component.notes = [];
    component.notesId = 'test';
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
