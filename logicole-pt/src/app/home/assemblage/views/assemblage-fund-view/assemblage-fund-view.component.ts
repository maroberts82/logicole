import {Component, OnInit} from '@angular/core';
import {Assemblage} from '../../models/assemblage.model';
import {Transition} from '@uirouter/core';
import {StateNavigationService} from '../../../../services/state-navigation.service';

@Component({
  selector: 'lc-assemblage-funds-association-view',
  templateUrl: './assemblage-fund-view.component.html'
})
export class AssemblageFundViewComponent implements OnInit {

  private transitionParams: any;

  public assemblage: Assemblage;

  constructor(private transition: Transition,
              private stateNavigationService: StateNavigationService) { }

  public ngOnInit(): void {

    this.transitionParams = this.transition.params();

    if (this.transitionParams) {

      if (this.transitionParams.assemblage) {
        this.assemblage = this.transitionParams.assemblage;
      }
    }
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }
}
