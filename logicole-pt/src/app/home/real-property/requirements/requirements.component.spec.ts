import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RequirementsComponent} from './requirements.component';
import {UIRouterModule} from '@uirouter/angular';

describe('RequirementsComponent', () => {
  let component: RequirementsComponent;
  let fixture: ComponentFixture<RequirementsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [UIRouterModule.forRoot()],
      declarations: [ RequirementsComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
