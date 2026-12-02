package com.nicebook.nicebookpay.controller;

import com.nicebook.nicebookpay.config.PayConstant;
import com.nicebook.nicebookpay.entity.XdBookOrder;
import com.nicebook.nicebookpay.service.XdBookFeedbackService;
import com.nicebook.nicebookpay.service.XdBookOrderService;
import com.nicebook.nicebookpay.service.XdBookWeChatPayService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PaymentTimeUpdateTests {

    @Test
    void weChatNotifyUpdatesPaymentTime() {
        WeChatController controller = new WeChatController();
        XdBookOrderService orderService = mock(XdBookOrderService.class);
        XdBookWeChatPayService weChatPayService = mock(XdBookWeChatPayService.class);
        XdBookFeedbackService feedbackService = mock(XdBookFeedbackService.class);
        ReflectionTestUtils.setField(controller, "orderService", orderService);
        ReflectionTestUtils.setField(controller, "bookWeChatPayService", weChatPayService);
        ReflectionTestUtils.setField(controller, "bookFeedbackService", feedbackService);

        XdBookOrder paidOrder = new XdBookOrder();
        paidOrder.setOrderid("ORDER-1");
        paidOrder.setPayState(PayConstant.PAY_YES);
        when(weChatPayService.decryptOrder("encrypted"))
                .thenReturn("{\"out_trade_no\":\"ORDER-1\",\"transaction_id\":\"WX-1\",\"amount\":{\"payer_total\":100}}");
        when(orderService.updatePaySuccess(eq("ORDER-1"), eq("WX-1"), any(Date.class))).thenReturn(1);
        when(orderService.getByOrderId("ORDER-1")).thenReturn(paidOrder);

        controller.notify("encrypted");

        verify(orderService).updatePaySuccess(eq("ORDER-1"), eq("WX-1"), any(Date.class));
    }

    @Test
    void ysPayNotifyUpdatesPaymentTime() {
        YsPayController controller = new YsPayController();
        XdBookOrderService orderService = mock(XdBookOrderService.class);
        XdBookFeedbackService feedbackService = mock(XdBookFeedbackService.class);
        ReflectionTestUtils.setField(controller, "orderService", orderService);
        ReflectionTestUtils.setField(controller, "feedbackService", feedbackService);

        XdBookOrder order = new XdBookOrder();
        order.setId(1);
        order.setOrderid("ORDER-2");
        order.setPayState(PayConstant.PAY_NO);
        when(orderService.getByOrderId("ORDER-2")).thenReturn(order);
        when(orderService.updateById(any(XdBookOrder.class))).thenReturn(true);
        when(orderService.getById(1)).thenReturn(order);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod("POST");
        request.setRequestURI("/api/yspay/notify");
        request.setParameter("out_trade_no", "ORDER-2");
        request.setParameter("trade_no", "YS-1");
        request.setParameter("trade_status", "TRADE_SUCCESS");
        request.setParameter("total_amount", "1.00");

        controller.notify(request);

        verify(orderService).updateById(any(XdBookOrder.class));
        assertNotNull(order.getPaymentTime());
    }
}
