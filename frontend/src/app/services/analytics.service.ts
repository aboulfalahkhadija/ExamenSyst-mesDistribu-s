import { Injectable, NgZone } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { OrderAnalyticsResult } from '../models/models';

@Injectable({
  providedIn: 'root'
})
export class AnalyticsService {
  private gatewayUrl = 'http://localhost:8888/analytics';

  constructor(private http: HttpClient, private zone: NgZone) {}

  getRealtimeAnalytics(): Observable<OrderAnalyticsResult> {
    return this.http.get<OrderAnalyticsResult>(`${this.gatewayUrl}/realtime`);
  }

  getAnalyticsEventStream(): Observable<OrderAnalyticsResult> {
    return new Observable(observer => {
      const eventSource = new EventSource(`${this.gatewayUrl}/stream`);

      eventSource.onmessage = event => {
        this.zone.run(() => {
          const data: OrderAnalyticsResult = JSON.parse(event.data);
          observer.next(data);
        });
      };

      eventSource.onerror = error => {
        this.zone.run(() => {
          observer.error(error);
        });
      };

      return () => {
        eventSource.close();
      };
    });
  }
}
