import { Component, OnDestroy, OnInit } from '@angular/core';
import { AnalyticsService } from '../../services/analytics.service';
import { OrderAnalyticsResult } from '../../models/models';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-analytics',
  templateUrl: './analytics.component.html'
})
export class AnalyticsComponent implements OnInit, OnDestroy {
  analytics: OrderAnalyticsResult = {
    orderCount: 0,
    totalAmount: 0,
    windowStart: Date.now(),
    windowEnd: Date.now() + 5000
  };

  history: OrderAnalyticsResult[] = [];
  connected = false;
  private sseSub?: Subscription;

  constructor(private analyticsService: AnalyticsService) {}

  ngOnInit(): void {
    // Premier appel direct
    this.analyticsService.getRealtimeAnalytics().subscribe({
      next: res => {
        if (res) this.analytics = res;
      }
    });

    // Connexion au flux SSE temps réel
    this.sseSub = this.analyticsService.getAnalyticsEventStream().subscribe({
      next: data => {
        this.connected = true;
        this.analytics = data;
        this.history.unshift(data);
        if (this.history.length > 10) {
          this.history.pop();
        }
      },
      error: err => {
        console.error('Erreur SSE Kafka Streams', err);
        this.connected = false;
      }
    });
  }

  ngOnDestroy(): void {
    if (this.sseSub) {
      this.sseSub.unsubscribe();
    }
  }
}
