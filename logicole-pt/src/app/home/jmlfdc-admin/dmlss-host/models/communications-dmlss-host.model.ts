import {DmlssHostRef} from './dmlss-host-ref.model';

export class CommunicationsDmlssHost {
  public id: string = '';
  public lastSuccessfulSqlConnection: Date;
  public lastSqlConnectionAttempt: Date;
  public lastSqlConnectionFailure: Date;
  public lastSqlFailureErrorMessage: string = '';
  public lastSuccessfulHttpConnection: Date;
  public lastHttpConnectionAttempt: Date;
  public lastHttpConnectionFailure: Date;
  public lastHttpFailureErrorMessage: string = '';
  public dmlssHostRef: DmlssHostRef;
}
