import {Component, EventEmitter, Output} from '@angular/core';
import {RouteConstants} from '../../../constants';

@Component({
  selector: 'lc-security-card',
  templateUrl: './security-card.component.html'
})
export class SecurityCardComponent {

  public userAgreementPage = RouteConstants.USER_AGREEMENT.name;

  @Output() public acknowledgeClicked: EventEmitter<void> = new EventEmitter<void>();

  constructor() {
  }

}
